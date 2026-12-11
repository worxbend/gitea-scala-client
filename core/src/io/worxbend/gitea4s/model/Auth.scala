package io.worxbend.gitea4s.model

/** How a request authenticates against Gitea.
  *
  * `toString` shows every secret (token, password, OAuth2 token) as `***`.
  * [[Auth.Basic]] keeps the username, which identifies the account and is not a
  * credential; [[Auth.Anonymous]] has nothing to hide. Credentials reach logs by
  * the most ordinary route there is — interpolating a value into a log line, or
  * a failure rendering the config that contains it — and the default `toString`
  * a `case` gets from the compiler would print the secret verbatim. Read the
  * field directly when you genuinely need the value.
  */
enum Auth:
  /** A personal access token, sent as `Authorization: token <value>`. */
  case Token(value: String)
  /** Username and password, sent as HTTP Basic: `Authorization: Basic <base64(username:password)>`. */
  case Basic(username: String, password: String)
  /** An OAuth2 access token, sent as `Authorization: Bearer <token>`. */
  case OAuth2(token: String)
  /** No credentials: no `Authorization` header is sent. */
  case Anonymous

  // Defined once on the enum rather than per case: an enum case that takes
  // parameters cannot carry its own body in Scala 3.
  override def toString: String = this match
    case Token(_) => "Auth.Token(***)"
    case Basic(username, _) => s"Auth.Basic($username, ***)"
    case OAuth2(_) => "Auth.OAuth2(***)"
    case Anonymous => "Auth.Anonymous"
