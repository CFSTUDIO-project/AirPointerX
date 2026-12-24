package com.cfstudio.airpointerx;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import com.cfstudio.airpointerx.util.PairingCode;
import org.junit.Test;
public class PairingCodeTest {
 @Test public void generatedCodesAreSixDigits(){
  for(int i=0;i<100;i++){String code=PairingCode.generate();assertEquals(6,code.length());assertTrue(code.matches("[0-9]{6}"));}
 }
}
