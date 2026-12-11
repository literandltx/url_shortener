package com.literandltx.server.exception.custom;

public class ShortLinkExpiredException extends RuntimeException {

    public ShortLinkExpiredException(String shortCode) {
        super("ShortLink " + shortCode + " has expired");
    }

}