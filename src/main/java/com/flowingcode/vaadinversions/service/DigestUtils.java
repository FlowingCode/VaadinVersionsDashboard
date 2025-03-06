package com.flowingcode.vaadinversions.service;

import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class DigestUtils {

  public static void validateDigest(String digest, byte data[]) throws IOException {
    if (!computeDigest(data).equals(digest)) {
      throw new IOException("Digest mismatch");
    }
  }

  public static String computeDigest(byte data[]) throws IOException {
    try {
      MessageDigest md = MessageDigest.getInstance("SHA1");
      return digestToString(md.digest(data));
    } catch (NoSuchAlgorithmException e) {
      throw new IOException(e);
    }
  }

  public static String digestToString(byte[] digest) {
    StringBuilder sb = new StringBuilder();
    for (int i = 0; i < digest.length; i++) {
      sb.append(Integer.toString((digest[i] & 0xff) + 0x100, 16).substring(1));
    }
    return sb.toString();
  }

}
