package io.worxbend.gitea4s.internal

import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.model.Page
import zio.{Chunk, Ref, ZIO}
import zio.test.*

object PaginationSpec extends ZIOSpecDefault:
  private def page(values: Chunk[Int], pageNumber: Int, hasNext: Boolean): Page[Int] =
    Page(data = values, totalCount = None, page = pageNumber, pageSize = 2, hasNext = hasNext)

  def spec =
    suite("Pagination")(
      test("follows hasNext across non-empty pages") {
        for
          calls <- Ref.make(Chunk.empty[Int])
          items <- Pagination.paginated { p =>
            calls.update(_ :+ p) *> ZIO.succeed(page(Chunk(p), p, hasNext = p < 3))
          }.runCollect
          fetched <- calls.get
        yield assertTrue(items == Chunk(1, 2, 3), fetched == Chunk(1, 2, 3))
      },
      test("emits the items already fetched and then fails when a later page fails") {
        val failure = GiteaError.ServerError(503, "x")

        for
          calls <- Ref.make(Chunk.empty[Int])
          emitted <- Ref.make(Chunk.empty[Int])
          result <- Pagination.paginated { p =>
            calls.update(_ :+ p) *>
              (if p == 1 then ZIO.succeed(page(Chunk(1), 1, hasNext = true)) else ZIO.fail(failure))
          }.foreach(item => emitted.update(_ :+ item)).either
          items <- emitted.get
          fetched <- calls.get
        yield assertTrue(items == Chunk(1), result == Left(failure), fetched == Chunk(1, 2))
      },
      test("stops after an empty page even when the page still claims hasNext") {
        for
          calls <- Ref.make(Chunk.empty[Int])
          stream = Pagination.paginated { p =>
            calls.update(_ :+ p) *>
              ZIO.succeed {
                if p == 1 then page(Chunk(1, 2), 1, hasNext = true)
                else page(Chunk.empty[Int], p, hasNext = true)
              }
          }
          items <- stream.runCollect
          fetched <- calls.get
        yield assertTrue(
          items == Chunk(1, 2),
          // page 1 (data) then page 2 (empty -> stop); page 3 is never requested
          fetched == Chunk(1, 2)
        )
      },
      test("starts at the requested page instead of always at page 1") {
        for
          calls <- Ref.make(Chunk.empty[Int])
          stream = Pagination.paginatedFrom(7) { p =>
            calls.update(_ :+ p) *> ZIO.succeed(page(Chunk(p), p, hasNext = p < 9))
          }
          items <- stream.runCollect
          fetched <- calls.get
        yield assertTrue(items == Chunk(7, 8, 9), fetched == Chunk(7, 8, 9))
      },
      test("treats a start page below one as the first page") {
        for
          calls <- Ref.make(Chunk.empty[Int])
          stream = Pagination.paginatedFrom(0) { p =>
            calls.update(_ :+ p) *> ZIO.succeed(page(Chunk(p), p, hasNext = false))
          }
          _ <- stream.runCollect
          fetched <- calls.get
        yield assertTrue(fetched == Chunk(1))
      },
      test("fails rather than fetching a wrapped page number after the largest supported page") {
        for
          calls <- Ref.make(Chunk.empty[Int])
          result <- Pagination.paginatedFrom(Int.MaxValue) { p =>
            calls.update(_ :+ p) *> ZIO.succeed(page(Chunk(1), p, hasNext = true))
          }.runCollect.either
          fetched <- calls.get
        yield assertTrue(
          fetched == Chunk(Int.MaxValue),
          result == Left(GiteaError.DecodeError("Pagination exceeded the maximum supported page number", ""))
        )
      },
      test("emits the largest supported page before checking its continuation") {
        Pagination.paginatedFrom(Int.MaxValue) { p =>
          ZIO.succeed(page(Chunk(1), p, hasNext = true))
        }.take(1).runCollect.map(items => assertTrue(items == Chunk(1)))
      },
      test("finishes successfully at the largest supported page when there is no continuation") {
        Pagination.paginatedFrom(Int.MaxValue) { p =>
          ZIO.succeed(page(Chunk(1), p, hasNext = false))
        }.runCollect.map(items => assertTrue(items == Chunk(1)))
      }
    )
