package io.worxbend.gitea4s.internal.http

import zio.test.*

object PaginationLinksSpec extends ZIOSpecDefault:
  private def hasNext(link: String): Boolean =
    PaginationLinks.hasNext(List(link))

  private def announcesNext(name: String, link: String): Spec[Any, Nothing] =
    test(s"announces a next page for $name")(assertTrue(hasNext(link)))

  private def announcesNoNext(name: String, link: String): Spec[Any, Nothing] =
    test(s"announces no next page for $name")(assertTrue(!hasNext(link)))

  def spec =
    suite("PaginationLinks")(
      suite("a next relation")(
        announcesNext("a plain rel=next", """<https://gitea.example/x?page=2>; rel=next"""),
        announcesNext(
          "commas and semicolons inside the target and a quoted parameter",
          """<https://gitea.example/x?q=a,b;c>; title="comma,semicolon;"; rel=next"""
        ),
        announcesNext(
          "an escaped quote inside a quoted parameter",
          """<https://gitea.example/x>; title="an escaped \" quote, and ; delimiter"; rel=next"""
        ),
        announcesNext(
          "a next link after a prev link in one field",
          """<https://gitea.example/x?page=1>; rel=prev, <https://gitea.example/x?page=3>; rel=next"""
        ),
        announcesNext("a quoted list of relation types", """<https://gitea.example/x?page=3>; rel="prev next""""),
        announcesNext("a relation written in another case", """<https://gitea.example/x?page=3>; REL=Next"""),
        announcesNext(
          "an upper-case quoted relation with spaces around the equals sign",
          """<https://gitea.example/x?page=2>; REL = "NEXT""""
        ),
        announcesNext(
          "a valid next link followed by a link-value with an unterminated quote",
          """<https://gitea.example/x?page=3>; rel=next, <https://gitea.example/y>; title="open"""
        ),
        test("announces a next page when it sits in a later header value") {
          assertTrue(
            PaginationLinks.hasNext(
              List("""<https://gitea.example/x?page=1>; rel=prev""", """<https://gitea.example/x?page=3>; rel=next""")
            )
          )
        }
      ),
      suite("no next relation")(
        announcesNoNext("only a prev relation", """<https://gitea.example/x?page=1>; rel=prev"""),
        announcesNoNext("a relation that merely starts with next", """<https://gitea.example/x?page=3>; rel=nextpage"""),
        announcesNoNext("a bare target without parameters", """<https://gitea.example/x?page=3>"""),
        announcesNoNext("rel=\"next\" inside the target", """<https://gitea.example/x?rel="next">; rel=prev"""),
        announcesNoNext(
          "rel=\"next\" inside a quoted title",
          """<https://gitea.example/x>; title="rel=\"next\""; rel=prev"""
        ),
        announcesNoNext(
          "rel=next after a comma and semicolon inside a quoted title",
          """<https://gitea.example/x>; title="a comma, and semicolon; rel=next"; rel=prev"""
        ),
        announcesNoNext(
          "a quoted relation that merely starts with next",
          """<https://gitea.example/x>; rel="next-page""""
        ),
        announcesNoNext(
          "an extension relation URI ending in next",
          """<https://gitea.example/x>; rel="https://gitea.example/next""""
        ),
        announcesNoNext("a second rel parameter after the first", """<https://gitea.example/x>; rel=prev; rel=next"""),
        announcesNoNext(
          "a quoted relation followed by stray characters",
          """<https://gitea.example/x>; rel="next"unfinished"""
        ),
        announcesNoNext("an unterminated quote", """<https://gitea.example/x>; rel=next; title="open"""),
        announcesNoNext("an unterminated target", """<https://gitea.example/x>; rel=next; <https://gitea.example/y"""),
        announcesNoNext("an unterminated escape", """<https://gitea.example/x>; rel=next; title="\""""),
        announcesNoNext(
          "only a malformed link-value with an unterminated quote",
          """<https://gitea.example/y>; rel=next; title="open, <https://gitea.example/z>; rel=prev"""
        ),
        announcesNoNext(
          "unescaped internal quotes around next in rel",
          """<https://gitea.example/x>; rel="foo" next "bar""""
        ),
        announcesNoNext(
          "malformed target with trailing garbage before semicolon",
          """<https://gitea.example/a> garbage <https://gitea.example/b>; rel=next"""
        ),
        test("announces no next page when there is no Link header") {
          assertTrue(!PaginationLinks.hasNext(Nil))
        }
      )
    )
