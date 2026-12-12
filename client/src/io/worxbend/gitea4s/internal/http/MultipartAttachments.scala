package io.worxbend.gitea4s.internal.http

import io.worxbend.gitea4s.GiteaConfig
import io.worxbend.gitea4s.http.{GiteaEndpoint, GiteaRequest, GiteaResponseMapper}
import io.worxbend.gitea4s.internal.http.EndpointMethods.httpMethod
import io.worxbend.gitea4s.model.AttachmentUpload
import io.worxbend.gitea4s.model.contract.Attachment
import sttp.client4.multipart
import sttp.model.StatusCode

/** Multipart attachment upload builder and RFC-safe `Content-Disposition` filename escaping. */
private[gitea4s] object MultipartAttachments:
  private val HexDigits: String = "0123456789ABCDEF"

  def uploadAttachment(
      config: GiteaConfig,
      endpoint: GiteaEndpoint,
      path: List[String],
      name: Option[String],
      upload: AttachmentUpload
  ): GiteaRequest[Attachment] =
    val method = endpoint.httpMethod
    val query = GiteaRequestQueries.uploadAttachmentQuery(name)
    val request = GiteaRequestBuilder
      .jsonRequest(config)
      .method(method, GiteaRequestBuilder.apiUri(config.baseUrl, path, query))
      .multipartBody(multipart("attachment", upload.content.toArray).fileName(dispositionSafeFileName(upload.fileName)))
    GiteaRequestBuilder.jsonCall(
      config,
      endpoint,
      method,
      request,
      response => GiteaResponseMapper.decodeJsonAt[Attachment](response, StatusCode.Created)
    )

  private def needsDispositionEscape(ch: Char): Boolean =
    Character.isISOControl(ch) || ch == '"' || ch == '\\'

  /** Percent-encodes control characters, double quotes and backslashes, as OkHttp and browsers do.
    *
    * sttp writes the file name into `Content-Disposition` verbatim, so a CR or
    * LF in it would start a new part header, a double quote would end the
    * quoted `filename` value early, and a backslash would escape the closing
    * quote for an RFC quoted-string parser.
    */
  private def dispositionSafeFileName(fileName: String): String =
    val len = fileName.length
    var index = 0
    while index < len && !needsDispositionEscape(fileName.charAt(index)) do index += 1
    if index == len then fileName
    else
      val out = new java.lang.StringBuilder(len + 8)
      var sliceStart = 0
      while index < len do
        val ch = fileName.charAt(index)
        if needsDispositionEscape(ch) then
          if index > sliceStart then
            val _ = out.append(fileName, sliceStart, index)
          val code = ch.toInt
          val _ = out.append('%')
          val _ = out.append(HexDigits.charAt((code >>> 4) & 0xf))
          val _ = out.append(HexDigits.charAt(code & 0xf))
          sliceStart = index + 1
        index += 1
      if sliceStart < len then
        val _ = out.append(fileName, sliceStart, len)
      out.toString
