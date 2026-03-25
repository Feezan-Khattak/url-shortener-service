package com.url.shortner.utils;

public class Base62 {

   private Base62() {
      // Private constructor to prevent instantiation
   }

   private static final String BASE_62 = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";

   public static String encode(long id) {
      StringBuilder sb = new StringBuilder();

      while (id > 0) {
         sb.append(BASE_62.charAt((int) (id % 62)));
         id /= 62;
      }

      return sb.reverse().toString();
   }
}
