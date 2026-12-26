package com.github.pawelkrol.Afterimage
package Format

import org.scalatest.freespec.AnyFreeSpec

import File.File
import Memory.Address
import Mode.{CBM, HiRes}

class HiResBitmapFormatSpec extends AnyFreeSpec {

  "hires bitmap format create" in {
    val addr: Address = HiResBitmap.load
    val data: Array[Byte] = Array.fill(HiResBitmap.size){0x00}
    assert(HiResBitmap(addr, data).isInstanceOf[HiResBitmap])
  }

  "hires bitmap format irrelevant address" in {
    val addr: Address = 0xffff
    val data: Array[Byte] = Array.fill(HiResBitmap.size){0x00}
    assert(HiResBitmap(addr, data).isInstanceOf[HiResBitmap])
  }

  "hires bitmap format too much data" in {
    intercept[IllegalArgumentException] {
      val addr: Address = HiResBitmap.load
      val data: Array[Byte] = Array.fill(HiResBitmap.size + 1){0x00}
      HiResBitmap(addr, data)
    }
  }

  "hires bitmap format too little data" in {
    intercept[IllegalArgumentException] {
      val addr: Address = HiResBitmap.load
      val data: Array[Byte] = Array.fill(HiResBitmap.size - 1){0x00}
      HiResBitmap(addr, data)
    }
  }

  "hires bitmap format empty data" in {
    intercept[IllegalArgumentException] {
      val addr: Address = HiResBitmap.load
      val data: Array[Byte] = Array()
      HiResBitmap(addr, data)
    }
  }

  "hires bitmap config file addr" in {
   assert(HiResBitmap.load.value == 0x0000)
  }

  "hires bitmap config file size" in {
   assert(HiResBitmap.size == 0x1f40)
  }

  def setupEmptyTestHiResData() = {
    HiRes(Array.fill(HiRes.size("bitmap")){0x00})
  }

  def setupEmptyTestHiResBitmapData() = {
    HiResBitmap(
      HiResBitmap.load,
      Array.fill(HiResBitmap.size){0x00}
    )
  }

  "hires data serialization" in {
    val hiResImage = setupEmptyTestHiResData()
    val hiResBitmapImage = setupEmptyTestHiResBitmapData()
    assert(HiResBitmap(hiResImage).equals(hiResBitmapImage))
  }

  "convert Art Studio picture to hires bitmap" in {
    val artStudio: String = getClass.getResource("/images/art-studio.pic").toString.replace("file:", "")
    val picture: CBM = File.load(artStudio)
    val hiRes: HiResBitmap = HiResBitmap(picture.asInstanceOf[Mode.HiRes])

    val expectedBitmapRow1: Array[Byte] = Array(
      0xff, 0xff, 0xff, 0xff, 0xff, 0xff, 0xff, 0xff,
      0x00, 0x7e, 0x7e, 0x7e, 0x7e, 0x7e, 0x7e, 0x00,
      0xff, 0xff, 0xff, 0xff, 0xff, 0xff, 0xff, 0xff,
      0x00, 0x7e, 0x7e, 0x7e, 0x7e, 0x7e, 0x7e, 0x00,
      0xff, 0xff, 0xff, 0xff, 0xff, 0xff, 0xff, 0xff,
    ).map(_.toByte)
    assert(hiRes.data.slice(0x0000, 0x0028).sameElements(expectedBitmapRow1))

    val expectedBitmapRow2: Array[Byte] = Array(
      0x00, 0x00, 0x00, 0x18, 0x18, 0x00, 0x00, 0x00,
      0xff, 0x81, 0x81, 0x81, 0x81, 0x81, 0x81, 0xff,
      0x00, 0x00, 0x00, 0x18, 0x18, 0x00, 0x00, 0x00,
      0xff, 0x81, 0x81, 0x81, 0x81, 0x81, 0x81, 0xff,
      0x00, 0x00, 0x00, 0x18, 0x18, 0x00, 0x00, 0x00,
    ).map(_.toByte)
    assert(hiRes.data.slice(0x0140, 0x0168).sameElements(expectedBitmapRow2))
  }
}
