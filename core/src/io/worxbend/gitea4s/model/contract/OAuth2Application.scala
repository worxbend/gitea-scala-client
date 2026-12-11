package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** The `OAuth2Application` contract definition.
  *
  * @param clientId The client ID of the OAuth2 application
  * @param clientSecret The client secret of the OAuth2 application
  * @param confidentialClient Whether the client is confidential
  * @param created The timestamp when the application was created
  * @param id The unique identifier of the OAuth2 application
  * @param name The name of the OAuth2 application
  * @param redirectUris The list of allowed redirect URIs
  * @param skipSecondaryAuthorization Whether to skip secondary authorization
  */
final case class OAuth2Application(
    @jsonField("client_id") clientId: Option[String] = None,
    @jsonField("client_secret") clientSecret: Option[String] = None,
    @jsonField("confidential_client") confidentialClient: Option[Boolean] = None,
    @jsonField("created") created: Option[Instant] = None,
    @jsonField("id") id: Option[Long] = None,
    @jsonField("name") name: Option[String] = None,
    @jsonField("redirect_uris") redirectUris: Option[List[String]] = None,
    @jsonField("skip_secondary_authorization") skipSecondaryAuthorization: Option[Boolean] = None
):
  override def toString: String = "OAuth2Application(<redacted>)"

object OAuth2Application:
  given JsonCodec[OAuth2Application] = DeriveJsonCodec.gen[OAuth2Application]
