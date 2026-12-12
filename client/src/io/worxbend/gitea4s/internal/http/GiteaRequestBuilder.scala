package io.worxbend.gitea4s.internal.http

import io.worxbend.gitea4s.{Accept, CredentialHeaders, GiteaConfig}
import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.http.{GiteaDownloadRequest, GiteaEndpoint, GiteaRequest, GiteaResponseMapper}
import io.worxbend.gitea4s.internal.http.EndpointMethods.httpMethod
import io.worxbend.gitea4s.internal.http.GiteaRequestQueries.querySegmentEncoding
import io.worxbend.gitea4s.model.Page
import sttp.client4.*
import sttp.model.{MediaType, Method, Uri}
import zio.Chunk
import zio.json.JsonDecoder

/** Internal HTTP request construction, OTP redirect containment, URI assembly, and pagination helpers. */
private[gitea4s] object GiteaRequestBuilder:
  // sttp's `asStringAlways` and `asByteArrayAlways` are `def`s whose bodies
  // capture the charset, so every call rebuilds an identical description graph
  // for what is a compile-time constant.
  private val stringResponse: ResponseAs[String] = asStringAlways
  private val byteArrayResponse: ResponseAs[Array[Byte]] = asByteArrayAlways

  /** Ceiling on a buffered JSON (or diff/patch) response body.
    *
    * sttp's default is no limit at all, so a hostile or simply broken server
    * could stream an unbounded body into the heap; `readTimeout` does not
    * help, because a body that arrives steadily never trips it. Real Gitea API
    * pages are orders of magnitude below this.
    *
    * The limit counts bytes as they arrive on the wire, before decompression:
    * both shipped backends apply it to the raw body and decompress afterwards,
    * and `basicRequest` sends `Accept-Encoding: gzip, deflate`. A highly
    * compressible payload can therefore still expand well past this figure
    * once decoded, which is why the number is a safety ceiling rather than a
    * tight bound.
    */
  private val jsonBodyLimitBytes: Long = 32L * 1024 * 1024

  val jsonBaseRequest: PartialRequest[Either[String, String]] =
    basicRequest.maxResponseBodyLength(jsonBodyLimitBytes)

  val jsonNoRedirectsRequest: PartialRequest[Either[String, String]] =
    jsonBaseRequest.followRedirects(false)

  /** The base request for a JSON endpoint, carrying the body-size ceiling and OTP redirect policy. */
  def jsonRequest(config: GiteaConfig): PartialRequest[Either[String, String]] =
    if config.otp.isDefined then jsonNoRedirectsRequest else jsonBaseRequest

  /** Stops a configured one-time password from being replayed to a redirect target.
    *
    * sttp strips `Authorization` on every redirect, so the API token is never
    * forwarded. It does not strip `X-Gitea-OTP`, which is not in its sensitive
    * header set, so a `Location` pointing anywhere — including a plain-HTTP
    * host — would receive the second factor. Wrapping the backend in another
    * `FollowRedirectsBackend` with a wider sensitive set does not help: the
    * inner, default-configured wrapper is closer to the socket and handles the
    * 3xx before the outer one ever sees it. Declining to follow redirects at
    * all is the containment that works, and it only applies to configs that
    * actually set an OTP.
    */
  def redirectPolicy[T](config: GiteaConfig, request: PartialRequest[T]): PartialRequest[T] =
    containingOtp(config, request)

  /** [[redirectPolicy]] for a request that already has a method and URI. */
  def redirectPolicy[T](config: GiteaConfig, request: Request[T]): Request[T] =
    containingOtp(config, request)

  def withJsonBody(config: GiteaConfig, request: Request[String], json: String): Request[String] =
    val sanitizedUri = UriSanitization.stripUserInfoAndFragment(request.uri)
    val sanitizedRequest = if sanitizedUri eq request.uri then request else request.copy(uri = sanitizedUri)
    redirectPolicy(config, withJson(sanitizedRequest, json).headers(config.headersAccepting(Accept.Json)))

  def jsonCall[A](
      config: GiteaConfig,
      endpoint: GiteaEndpoint,
      method: Method,
      request: Request[Either[String, String]],
      decode: Response[String] => Either[GiteaError, A],
      accept: Accept = Accept.Json
  ): GiteaRequest[A] =
    GiteaRequest(
      endpoint = endpoint,
      request = request
        .response(stringResponse)
        .readTimeout(config.timeout)
        .headers(config.headersAccepting(accept)),
      decode = decode,
      retryable = EndpointMethods.isReadOnly(method)
    )

  /** Builds one JSON endpoint call for `GiteaRequests.fromContract`. */
  def call[A](
      config: GiteaConfig,
      endpoint: GiteaEndpoint,
      path: List[String],
      query: List[(String, String)],
      body: Option[String],
      decode: Response[String] => Either[GiteaError, A],
      contentType: MediaType,
      accept: Accept
  ): GiteaRequest[A] =
    call(endpoint.httpMethod, config, endpoint, path, query, body, decode, contentType, accept)

  def get[A](
      config: GiteaConfig,
      endpoint: GiteaEndpoint,
      path: List[String],
      query: List[(String, String)],
      decode: Response[String] => Either[GiteaError, A],
      accept: Accept = Accept.Json
  ): GiteaRequest[A] =
    verbCall(Method.GET, config, endpoint, path, query, None, decode, accept)

  def post[A](
      config: GiteaConfig,
      endpoint: GiteaEndpoint,
      path: List[String],
      decode: Response[String] => Either[GiteaError, A],
      body: Option[String] = None,
      query: List[(String, String)] = Nil
  ): GiteaRequest[A] =
    verbCall(Method.POST, config, endpoint, path, query, body, decode, Accept.Json)

  def put[A](
      config: GiteaConfig,
      endpoint: GiteaEndpoint,
      path: List[String],
      decode: Response[String] => Either[GiteaError, A],
      body: Option[String] = None
  ): GiteaRequest[A] =
    verbCall(Method.PUT, config, endpoint, path, Nil, body, decode, Accept.Json)

  def patch[A](
      config: GiteaConfig,
      endpoint: GiteaEndpoint,
      path: List[String],
      decode: Response[String] => Either[GiteaError, A],
      body: Option[String] = None
  ): GiteaRequest[A] =
    verbCall(Method.PATCH, config, endpoint, path, Nil, body, decode, Accept.Json)

  def delete[A](
      config: GiteaConfig,
      endpoint: GiteaEndpoint,
      path: List[String],
      decode: Response[String] => Either[GiteaError, A],
      body: Option[String] = None
  ): GiteaRequest[A] =
    verbCall(Method.DELETE, config, endpoint, path, Nil, body, decode, Accept.Json)

  def getBytes(
      config: GiteaConfig,
      endpoint: GiteaEndpoint,
      path: List[String],
      query: List[(String, String)]
  ): GiteaRequest[Chunk[Byte]] =
    val built = binaryGet(config, download(config, endpoint, path, query))
    GiteaRequest.withBody[Chunk[Byte], Array[Byte]](
      endpoint = endpoint,
      request = built.response(byteArrayResponse),
      decode = GiteaResponseMapper.decodeBytes,
      retryable = EndpointMethods.isReadOnly(built.method)
    )

  def download(
      config: GiteaConfig,
      endpoint: GiteaEndpoint,
      path: List[String],
      query: List[(String, String)]
  ): GiteaDownloadRequest =
    GiteaDownloadRequest(
      endpoint = endpoint,
      uri = apiUri(config.baseUrl, path, query),
      headers = config.headersAccepting(Accept.OctetStream),
      timeout = config.timeout
    )

  def binaryGet(
      config: GiteaConfig,
      descriptor: GiteaDownloadRequest
  ): Request[Either[String, String]] =
    val disableRedirects = shouldDisableRedirects(config, descriptor.headers.keys)
    // Deliberately uncapped: large archives are ordinary; callers should prefer backend-zio's GiteaDownloads.
    basicRequest
      .followRedirects(!disableRedirects)
      .method(descriptor.endpoint.httpMethod, UriSanitization.stripUserInfoAndFragment(descriptor.uri))
      .headers(descriptor.headers)
      .readTimeout(descriptor.timeout)

  def apiUri(baseUrl: Uri, path: List[String], query: List[(String, String)]): Uri =
    val pathUri = UriSanitization
      .stripBaseUrlCredentials(baseUrl)
      .addPathSegments(apiPrefixSegments ::: path.map(Uri.Segment(_, pathSegmentEncoding)))
    if query.isEmpty then pathUri
    else
      pathUri.addQuerySegments(
        query.map((key, paramValue) =>
          Uri.QuerySegment.KeyValue(key, paramValue, querySegmentEncoding, querySegmentEncoding)
        )
      )

  def pagingQuery(page: Int, size: Int): List[(String, String)] =
    List("page" -> page.toString, "limit" -> size.toString)

  def resolvedPageSize(config: GiteaConfig, requestedPage: Option[Int], requestedLimit: Option[Int]): (Int, Int) =
    (requestedPage.getOrElse(1), requestedLimit.getOrElse(config.pageSize))

  /** A plain paged GET: one whose only query parameters are `page` and `limit`. */
  def paginated[A: JsonDecoder](
      config: GiteaConfig,
      endpoint: GiteaEndpoint,
      path: List[String],
      page: Int
  ): GiteaRequest[Page[A]] =
    paginatedWindow[A](config, endpoint, path, Some(page), None)

  /** A paged GET whose window comes from a caller's `*Params` and whose reply is a plain JSON array. */
  def paginatedWindow[A: JsonDecoder](
      config: GiteaConfig,
      endpoint: GiteaEndpoint,
      path: List[String],
      requestedPage: Option[Int],
      requestedLimit: Option[Int],
      query: List[(String, String)] => List[(String, String)] = identity
  ): GiteaRequest[Page[A]] =
    pagedGet(
      config,
      endpoint,
      path,
      requestedPage,
      requestedLimit,
      query,
      GiteaResponseMapper.decodePage[A]
    )

  /** A paged GET with a caller-chosen page decoder, for replies wrapped in an envelope.
    *
    * The page and size are resolved once and fed to both the query sent and
    * the `Page` built from the reply, so the two cannot disagree.
    */
  def pagedGet[A](
      config: GiteaConfig,
      endpoint: GiteaEndpoint,
      path: List[String],
      requestedPage: Option[Int],
      requestedLimit: Option[Int],
      query: List[(String, String)] => List[(String, String)],
      decodePage: (Response[String], Int, Int) => Either[GiteaError, Page[A]]
  ): GiteaRequest[Page[A]] =
    val (page, size) = resolvedPageSize(config, requestedPage, requestedLimit)
    get(config, endpoint, path, query(pagingQuery(page, size)), decodePage(_, page, size))

  private def hasOtpHeader(headerNames: IterableOnce[String]): Boolean =
    headerNames.iterator.exists(_.equalsIgnoreCase(CredentialHeaders.Otp))

  private def shouldDisableRedirects(config: GiteaConfig, headerNames: => IterableOnce[String]): Boolean =
    config.otp.isDefined || hasOtpHeader(headerNames)

  private def containingOtp[PR <: PartialRequestBuilder[PR, ?]](config: GiteaConfig, request: PR): PR =
    if shouldDisableRedirects(config, request.headers.iterator.map(_.name)) then request.followRedirects(false)
    else request

  private def withJson[T](
      request: Request[T],
      json: String,
      contentType: MediaType = MediaType.ApplicationJson
  ): Request[T] =
    request.body(json).contentType(contentType)

  private def call[A](
      method: Method,
      config: GiteaConfig,
      endpoint: GiteaEndpoint,
      path: List[String],
      query: List[(String, String)],
      body: Option[String],
      decode: Response[String] => Either[GiteaError, A],
      contentType: MediaType,
      accept: Accept
  ): GiteaRequest[A] =
    val request = jsonRequest(config).method(method, apiUri(config.baseUrl, path, query))
    jsonCall(config, endpoint, method, body.fold(request)(withJson(request, _, contentType)), decode, accept)

  /** Builds a call through a verb-named helper, failing fast when the helper and its endpoint disagree on the verb. */
  private def verbCall[A](
      expected: Method,
      config: GiteaConfig,
      endpoint: GiteaEndpoint,
      path: List[String],
      query: List[(String, String)],
      body: Option[String],
      decode: Response[String] => Either[GiteaError, A],
      accept: Accept
  ): GiteaRequest[A] =
    val method = endpoint.httpMethod
    require(method == expected, s"${endpoint.operationId} is ${endpoint.method}, not $expected")
    call(method, config, endpoint, path, query, body, decode, MediaType.ApplicationJson, accept)

  /** Dot segments (`"."` and `".."`) are percent-encoded so caller-supplied path
    * parameters cannot trigger RFC 3986 path traversal on proxies or servers.
    */
  private val pathSegmentEncoding: String => String =
    case "."   => "%2E"
    case ".."  => "%2E%2E"
    case other => Uri.PathSegmentEncoding.Standard(other)

  private val apiPrefixSegments: List[Uri.Segment] =
    List(Uri.Segment("api", pathSegmentEncoding), Uri.Segment("v1", pathSegmentEncoding))
