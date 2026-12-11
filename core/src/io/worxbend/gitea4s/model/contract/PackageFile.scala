package io.worxbend.gitea4s.model.contract

import zio.json.*

/** PackageFile represents a package file
  *
  * @param id The unique identifier of the package file
  * @param md5 The MD5 hash of the package file
  * @param name The name of the package file
  * @param sha1 The SHA1 hash of the package file
  * @param sha256 The SHA256 hash of the package file
  * @param sha512 The SHA512 hash of the package file
  * @param size The size of the package file in bytes
  */
final case class PackageFile(
    @jsonField("id") id: Option[Long] = None,
    @jsonField("md5") md5: Option[String] = None,
    @jsonField("name") name: Option[String] = None,
    @jsonField("sha1") sha1: Option[String] = None,
    @jsonField("sha256") sha256: Option[String] = None,
    @jsonField("sha512") sha512: Option[String] = None,
    @jsonField("size") size: Option[Long] = None
)

object PackageFile:
  given JsonCodec[PackageFile] = DeriveJsonCodec.gen[PackageFile]
