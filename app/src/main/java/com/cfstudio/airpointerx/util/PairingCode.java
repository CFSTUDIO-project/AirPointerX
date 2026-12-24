package com.cfstudio.airpointerx.util;
import java.security.SecureRandom;
import java.util.Locale;
public final class PairingCode { private static final SecureRandom RANDOM=new SecureRandom(); private PairingCode(){} public static String generate(){return String.format(Locale.US,"%06d",RANDOM.nextInt(1_000_000));} }
