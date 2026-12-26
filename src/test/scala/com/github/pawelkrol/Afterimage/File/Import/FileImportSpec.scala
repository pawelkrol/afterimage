package com.github.pawelkrol.Afterimage
package File.Import

import ij.ImagePlus
import ij.process.ImageConverter

import org.scalatest.freespec.AnyFreeSpec
import org.scalatest.matchers.must.Matchers

import Colour.Palette
import File.File.{convert, loadImagePlus}
import Format.HiResBitmap
import Mode.CBM
import View.Image

class FileImportSpec extends AnyFreeSpec with Matchers {

  private val name = getClass.getResource("/images/bandzior-cuc.png").toString.replace("file:", "")

  "convert to hires instance" in {

    val mode = HiRes()
    val picture = convert(name, mode)

    assert(picture.isInstanceOf[Mode.HiRes])

    picture.pixel(x = 0, y = 28) must equal (0x0f)
    picture.pixel(x = 0, y = 29) must equal (0x00)
    picture.pixel(x = 0, y = 42) must equal (0x00)
    picture.pixel(x = 0, y = 43) must equal (0x01)
  }

  "create CBM image from pieces" in {

    val bufferedImage = loadImagePlus(name)

    val img = new ImagePlus(name, bufferedImage)
    val mode = HiRes()

    val imageConverter = new ImageConverter(img)
    imageConverter.convertToRGB()

    val pieces: Seq[Seq[Piece]] = mode.splitInto8x8Pieces(img)
    val picture = mode.createImage(from = pieces)

    picture.pixel(x = 0, y = 28) must equal (0x0f)
    picture.pixel(x = 0, y = 29) must equal (0x00)
    picture.pixel(x = 0, y = 42) must equal (0x00)
    picture.pixel(x = 0, y = 43) must equal (0x01)
  }

  "converted image hires shower view" ignore {

    val mode = HiRes()
    val picture = convert(name, mode)
    val palette = Palette("default")
    Image(picture.asInstanceOf[Mode.HiRes], palette).show()
    0 must equal (1)
  }

  "convert PNG image to hires bitmap with an explicit background colour" in {

    val source: String = getClass.getResource("/images/hires-bitmap.png").toString.replace("file:", "")
    val palette: Palette = Palette("default")
    val backgroundColour: Int = 0x01
    val importMode: Mode = HiRes(Some(backgroundColour.toByte), palette)
    val picture: CBM = convert(source, importMode)
    val hiResBitmap: HiResBitmap = HiResBitmap(picture.asInstanceOf[Mode.HiRes])

    val expectedBitmapRow1: Array[Byte] = Array(
      0xff, 0xff, 0xff, 0xff, 0xff, 0xff, 0xff, 0xff,
      0x00, 0x7e, 0x7e, 0x7e, 0x7e, 0x7e, 0x7e, 0x00,
      0xff, 0xff, 0xff, 0xff, 0xff, 0xff, 0xff, 0xff,
      0x00, 0x7e, 0x7e, 0x7e, 0x7e, 0x7e, 0x7e, 0x00,
      0xff, 0xff, 0xff, 0xff, 0xff, 0xff, 0xff, 0xff,
    ).map(_.toByte)
    hiResBitmap.data.slice(0x0000, 0x0028) must equal (expectedBitmapRow1)

    val expectedBitmapRow2: Array[Byte] = Array(
      0x00, 0x00, 0x00, 0x18, 0x18, 0x00, 0x00, 0x00,
      0xff, 0x81, 0x81, 0x81, 0x81, 0x81, 0x81, 0xff,
      0x00, 0x00, 0x00, 0x18, 0x18, 0x00, 0x00, 0x00,
      0xff, 0x81, 0x81, 0x81, 0x81, 0x81, 0x81, 0xff,
      0x00, 0x00, 0x00, 0x18, 0x18, 0x00, 0x00, 0x00,
    ).map(_.toByte)
    hiResBitmap.data.slice(0x0140, 0x0168) must equal (expectedBitmapRow2)
  }

  "convert PNG image to hires bitmap with a reversed background colour" in {

    val source: String = getClass.getResource("/images/hires-bitmap.png").toString.replace("file:", "")
    val palette: Palette = Palette("default")
    val backgroundColour: Int = 0x00
    val importMode: Mode = HiRes(Some(backgroundColour.toByte), palette)
    val picture: CBM = convert(source, importMode)
    val hiResBitmap: HiResBitmap = HiResBitmap(picture.asInstanceOf[Mode.HiRes])

    val expectedBitmapRow1: Array[Byte] = Array(
      0xff, 0xff, 0xff, 0xff, 0xff, 0xff, 0xff, 0xff,
      0x00, 0x7e, 0x7e, 0x7e, 0x7e, 0x7e, 0x7e, 0x00,
      0xff, 0xff, 0xff, 0xff, 0xff, 0xff, 0xff, 0xff,
      0x00, 0x7e, 0x7e, 0x7e, 0x7e, 0x7e, 0x7e, 0x00,
      0xff, 0xff, 0xff, 0xff, 0xff, 0xff, 0xff, 0xff,
    ).map(_.toByte)
    hiResBitmap.data.slice(0x0000, 0x0028) must equal (expectedBitmapRow1)

    val expectedBitmapRow2: Array[Byte] = Array(
      0x00, 0x00, 0x00, 0x18, 0x18, 0x00, 0x00, 0x00,
      0xff, 0x81, 0x81, 0x81, 0x81, 0x81, 0x81, 0xff,
      0x00, 0x00, 0x00, 0x18, 0x18, 0x00, 0x00, 0x00,
      0xff, 0x81, 0x81, 0x81, 0x81, 0x81, 0x81, 0xff,
      0x00, 0x00, 0x00, 0x18, 0x18, 0x00, 0x00, 0x00,
    ).map(_.toByte)
    hiResBitmap.data.slice(0x0140, 0x0168) must equal (expectedBitmapRow2)
  }

  "convert PNG image to hires bitmap without an explicit background colour" in {

    val source: String = getClass.getResource("/images/hires-bitmap.png").toString.replace("file:", "")
    val palette: Palette = Palette("default")
    val importMode: Mode = HiRes(None, palette)
    val picture: CBM = convert(source, importMode)
    val hiResBitmap: HiResBitmap = HiResBitmap(picture.asInstanceOf[Mode.HiRes])

    val expectedBitmapRow1: Array[Byte] = Array(
      0xff, 0xff, 0xff, 0xff, 0xff, 0xff, 0xff, 0xff,
      0x00, 0x7e, 0x7e, 0x7e, 0x7e, 0x7e, 0x7e, 0x00,
      0xff, 0xff, 0xff, 0xff, 0xff, 0xff, 0xff, 0xff,
      0x00, 0x7e, 0x7e, 0x7e, 0x7e, 0x7e, 0x7e, 0x00,
      0xff, 0xff, 0xff, 0xff, 0xff, 0xff, 0xff, 0xff,
    ).map(_.toByte)
    hiResBitmap.data.slice(0x0000, 0x0028) must equal (expectedBitmapRow1)

    val expectedBitmapRow2: Array[Byte] = Array(
      0x00, 0x00, 0x00, 0x18, 0x18, 0x00, 0x00, 0x00,
      0xff, 0x81, 0x81, 0x81, 0x81, 0x81, 0x81, 0xff,
      0x00, 0x00, 0x00, 0x18, 0x18, 0x00, 0x00, 0x00,
      0xff, 0x81, 0x81, 0x81, 0x81, 0x81, 0x81, 0xff,
      0x00, 0x00, 0x00, 0x18, 0x18, 0x00, 0x00, 0x00,
    ).map(_.toByte)
    hiResBitmap.data.slice(0x0140, 0x0168) must equal (expectedBitmapRow2)
  }
}
