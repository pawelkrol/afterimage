package com.github.pawelkrol.Afterimage
package File

import ij.ImagePlus
import ij.process.ImageConverter

import java.awt.image.BufferedImage
import java.io.File
import java.net.URI.create

import javax.imageio.ImageIO.read

import scala.util.control.NonFatal

import Format.{AdvancedArtStudio,AmicaPaint,ArtStudio,Config,FacePainter,HiResBitmap,KoalaPainter}
import Memory.Address
import Mode.CBM
import Util.Util.{loadBytes, normalisedName}

/** Factory for instances derived from [[com.github.pawelkrol.Afterimage.Mode.CBM]]. */
object File {

  /** Loads image data from file.
    *
    * @param name CBM image file name
    * @return a new instance of a class derived from `Mode` with the image mode determined by the file data
    */
  def load(name: String): CBM = {

    val source: Array[Byte] = loadBytes(name)

    val load = source.take(2).map(_.toByte)
    val addr = Address(load.head, load.last);

    val data = source.drop(2).map(_.toByte)

    try {
      return FacePainter(addr, data).extractData()
    }
    catch {
      case NonFatal(_) =>
    }

    try {
      return KoalaPainter(addr, data).extractData()
    }
    catch {
      case NonFatal(_) =>
    }

    try {
      return AdvancedArtStudio(addr, data).extractData()
    }
    catch {
      case NonFatal(_) =>
    }

    try {
      return AmicaPaint.unpack(addr, data).extractData()
    }
    catch {
      case NonFatal(_) =>
    }

    try {
      return ArtStudio(addr, data).extractData()
    }
    catch {
      case NonFatal(_) =>
    }

    try {
      return HiResBitmap(addr, data).extractData()
    }
    catch {
      case NonFatal(_) =>
    }

    throw new IllegalArgumentException("Invalid image data: unrecognised graphics format")
  }

  /** Imports image data from file.
    *
    * @param name PC image file name
    * @param mode image converter to use while processing image data
    * @return a new instance of a class derived from `Mode` with the image mode determined by a converter used to import data
    */
  def convert(name: String, mode: Import.Mode): CBM = {

    // Load the buffered image directly via "ImageIO.read":
    val bufferedImage: BufferedImage = loadImagePlus(name)

    // Construct an ImagePlus object from a file specified by a path:
    val imagePlus: ImagePlus = new ImagePlus(name, bufferedImage)

    // Convert an ImagePlus object to RGB:
    val imageConverter = new ImageConverter(imagePlus)
    imageConverter.convertToRGB()

    // Convert an ImagePlus object to one of Afterimage's CBM modes:
    mode.convert(imagePlus)
  }

  def loadImagePlus(name: String): BufferedImage = {
    val bufferedImage: BufferedImage =
      if (name.startsWith("jar:") || name.startsWith("file:"))
        read(create(normalisedName(name)).toURL)
      else
        read(new File(name))

    require(bufferedImage != null, s"Could not decode image: '${name}'")

    bufferedImage
  }
}
