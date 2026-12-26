package com.github.pawelkrol.Afterimage
package Helper

import java.io.{File, FileNotFoundException, InputStream}

import scala.io.Codec.ISO8859
import scala.io.Source
import scala.io.Source.fromFile
import scala.util.Using

object Resources {

  def testResourcePath(name: String) = getClass.getResource(name).toString.replace("file:", "")

  def testResourceData(file: File) = fromFile(file)(using ISO8859).toList

  def testResourceStream(name: String): InputStream =
    Option(getClass.getResourceAsStream(name)).getOrElse(throw new FileNotFoundException(s"Resource not found: $name"))

  def testResourceData(name: String): List[Char] =
    Using.resource(Source.fromInputStream(testResourceStream(name))(using ISO8859))(_.toList)
}
