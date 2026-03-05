package com.api.autoengine.core;

import org.apache.log.Logger;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;

public class Check {
    public Check(TestMysqlHelp testMysqlHelp, Logger logger) {
        testMysqlHelps = testMysqlHelp;
        loggers = logger;
    }

    private TestMysqlHelp testMysqlHelps;
    private Logger loggers;


    public long CheckT() throws ParseException {
        boolean flag = true;
        long c = 0;
        ArrayList<HashMap<String, String>> result = testMysqlHelps.CheckT();
        if (result.size() == 0) {
            testMysqlHelps.AddT();
        } else {
            String createtime = getcaseValue("create_time", result);
            String Updatetime = getcaseValue("lastmodify_time", result);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date createdate = sdf.parse(createtime);
            Date Updatedate = sdf.parse(Updatetime);
            LocalDateTime localCreateDateTime = createdate.toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDateTime();
            LocalDateTime localUpdatedateDateTime = Updatedate.toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDateTime();
            Duration duration = Duration.between(localCreateDateTime, localUpdatedateDateTime);
            long days = duration.toDays();
            c = days - 90;
            loggers.info("s :" + c);
            if (c <= 0) {
                testMysqlHelps.UpdateT();
            }
        }
        return c;
    }

    public String getcaseValue(String key, ArrayList<HashMap<String, String>> list) {
        if (list.size() > 0) {
            HashMap<String, String> hs = list.get(0);
            String value = hs.get(key);
            if (value != null) {
                value = value.trim();
            }
            return value;
        } else {
            return "";
        }
    }


}
