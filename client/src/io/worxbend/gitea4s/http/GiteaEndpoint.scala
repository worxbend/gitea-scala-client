package io.worxbend.gitea4s.http

/** One operation of the vendored Gitea Swagger contract (`gitea-v1.27.3.yaml`), as catalogued in
  * `GiteaEndpoints` and `GeneratedEndpoints`.
  *
  * @param method
  *   the HTTP verb of the Swagger path item: `GET`, `POST`, `PUT`, `PATCH` or `DELETE`. Matched
  *   case-insensitively after trimming; it must be a valid HTTP method token.
  * @param path
  *   the Swagger path template relative to `/api/v1`, with `{name}` placeholders for path parameters
  * @param operationId
  *   the Swagger `operationId`
  * @param parameters
  *   the Swagger `parameters` of the operation, in declaration order
  * @param response
  *   a label for the first declared success response: its `$ref` (such as `#/responses/User`),
  *   `type:<schema type>`, or `description: <first line>` when it has neither
  */
final case class GiteaEndpoint(
    method: String,
    path: String,
    operationId: String,
    parameters: List[GiteaParameter],
    response: String
)

/** One Swagger parameter of a [[GiteaEndpoint]].
  *
  * @param name
  *   the parameter name exactly as sent on the wire
  * @param in
  *   the Swagger location: `path`, `query`, `body`, `header` or `formData`
  * @param required
  *   the Swagger `required` flag; `false` when the contract omits it
  */
final case class GiteaParameter(name: String, in: String, required: Boolean)
