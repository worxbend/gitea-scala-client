package io.worxbend.gitea4s.internal.http

import zio.test.*

object PaginationLinksSpec extends ZIOSpecDefault:
  private def hasNext(link: String): Boolean =
    PaginationLinks.hasNext(List(link))

  def spec =
    suite("PaginationLinks")(
      test("keeps a next relation when commas and semicolons sit inside a target or a quote") {
        val links = List(
          """<https://gitea.example/x?page=2>; rel=next""",
          """<https://gitea.example/x?q=a,b;c>; title="comma,semicolon;"; rel=next""",
          """<https://gitea.example/x>; title="an escaped \" quote, and ; delimiter"; rel=next""",
          """<https://gitea.example/x?page=1>; rel=prev, <https://gitea.example/x?page=3>; rel=next"""
        )

        assertTrue(links.forall(hasNext))
      },
      test("rejects a field while a quote, a target, or an escape is still open") {
        val links = List(
          """<https://gitea.example/x>; rel=next; title="open""",
          """<https://gitea.example/x>; rel=next; <https://gitea.example/y""",
          """<https://gitea.example/x>; rel=next; title="\"""
        )

        assertTrue(links.forall(link => !hasNext(link)))
      }
    )
