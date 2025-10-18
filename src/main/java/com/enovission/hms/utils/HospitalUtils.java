package com.enovission.hms.utils;

import java.time.Year;

public class HospitalUtils {

    public static  String generateIdentityCardNumber(){
        /*
         * 2023 + randomSixDigits
         * */
        String name  = "VIVA";
        int min  =  100000;
        int max = 999999;

        // generate a random number between min and max

        int randNumber  = (int) Math.floor(Math.random() * (max - min + 1) + min);
        // convert current Year and the random number to string and concatenate them together

       // String  year =  String.valueOf(currentYear);
        String randomNumber = String.valueOf(randNumber);
        StringBuilder identityCardNumber = new StringBuilder();

        return identityCardNumber.append(name).append(randomNumber).toString();

    }
}
