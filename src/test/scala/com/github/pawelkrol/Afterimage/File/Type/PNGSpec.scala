package com.github.pawelkrol.Afterimage
package File.Type

import ij.ImagePlus

import java.nio.file.FileAlreadyExistsException
import java.nio.file.Files.{createTempFile, deleteIfExists}
import java.nio.file.Paths.get

import org.scalatest.freespec.AnyFreeSpec

import Colour.Palette
import File.File
import Mode.MultiColour
import View.Image

class PNGSpec extends AnyFreeSpec {

  def setupTempFile(): String = {

    val tmpFile = createTempFile("afterimage-", ".prg")
    tmpFile.toFile.deleteOnExit
    tmpFile.toAbsolutePath.toString
  }

  def cleanupTempFile(fileName: String): Unit = {
    deleteIfExists(get(fileName))
  }

  def setupTestData() = {
    val picture = MultiColour(
      Array.fill(MultiColour.size("bitmap")){0x00},
      Array.fill(MultiColour.size("screen")){0x00},
      Array.fill(MultiColour.size("colors")){0x00},
      0x00
    )
    PNG(Image(picture, Palette("default")))
  }

  def buildImageConverter(resourceImage: String) = {
    val name = getClass.getResource(resourceImage).toString.replace("file:", "")
    val picture = File.load(name)
    PNG(Image(picture, Palette("default")))
  }

  "create PNG" in {
    val png = setupTestData()
    assert(png.isInstanceOf[PNG])
  }

  "koala painter to PNG" in {
    val png = buildImageConverter("/images/frighthof83-yazoo.kla")

    val fileName = setupTempFile()

    png.save(fileName, true)

    val image = new ImagePlus(fileName)
    assert(image.isInstanceOf[ImagePlus])

    cleanupTempFile(fileName)
  }

  "art studio to PNG" in {
    val png = buildImageConverter("/images/desolate-deev.aas")

    val fileName = setupTempFile()

    png.save(fileName, true)

    val image = new ImagePlus(fileName)
    assert(image.isInstanceOf[ImagePlus])

    cleanupTempFile(fileName)
  }

  "overwrite if exists save parameter" in {
    val png = setupTestData()

    val fileName = setupTempFile()

    png.save(fileName, true)
    png.save(fileName, true)

    val image = new ImagePlus(fileName)
    assert(image.isInstanceOf[ImagePlus])

    intercept[FileAlreadyExistsException] {
      png.save(fileName, false)
    }

    cleanupTempFile(fileName)
  }

  "PNG default scale factor" in {
    val png = buildImageConverter("/images/desolate-deev.aas")

    val fileName = setupTempFile()

    png.save(fileName, true)

    val image = new ImagePlus(fileName)
    assert(image.getWidth == 320)
    assert(image.getHeight == 200)

    cleanupTempFile(fileName)
  }

  "PNG custom scale factor" in {
    val png = buildImageConverter("/images/desolate-deev.aas")

    val fileName = setupTempFile()
    val scaleFactor = 3

    png.save(fileName, true, scaleFactor)

    val image = new ImagePlus(fileName)
    assert(image.getWidth == scaleFactor * 320)
    assert(image.getHeight == scaleFactor * 200)

    cleanupTempFile(fileName)
  }
}
