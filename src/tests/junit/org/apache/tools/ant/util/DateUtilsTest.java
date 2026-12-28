/*
 *  Licensed to the Apache Software Foundation (ASF) under one or more
 *  contributor license agreements.  See the NOTICE file distributed with
 *  this work for additional information regarding copyright ownership.
 *  The ASF licenses this file to You under the Apache License, Version 2.0
 *  (the "License"); you may not use this file except in compliance with
 *  the License.  You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 *
 */
package org.apache.tools.ant.util;

import java.text.ParseException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.TimeZone;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * TestCase for DateUtils.
 *
 */
public class DateUtilsTest {


    @Test
    public void testElapsedTime() {
        String text = DateUtils.formatElapsedTime(50 * 1000);
        assertEquals("50 seconds", text);
        text = DateUtils.formatElapsedTime(65 * 1000);
        assertEquals("1 minute 5 seconds", text);
        text = DateUtils.formatElapsedTime(120 * 1000);
        assertEquals("2 minutes 0 seconds", text);
        text = DateUtils.formatElapsedTime(121 * 1000);
        assertEquals("2 minutes 1 second", text);
    }

    /**
     * @see <a href="https://issues.apache.org/bugzilla/show_bug.cgi?id=44659">bug 44659</a>
     */
    @Test
    public void testLongElapsedTime() {
        assertEquals("2926 minutes 13 seconds",
                     DateUtils.formatElapsedTime(1000 * 175573));
        assertEquals("153722867280912 minutes 55 seconds",
                     DateUtils.formatElapsedTime(Long.MAX_VALUE));
    }

    @Test
    public void testDateTimeISO() {
        TimeZone timeZone = TimeZone.getTimeZone("GMT+1");
        Calendar cal = Calendar.getInstance(timeZone);
        cal.set(2002, 1, 23, 10, 11, 12);
        String text = DateUtils.format(cal.getTime(),
                DateUtils.ISO8601_DATETIME_PATTERN);
        assertEquals("2002-02-23T09:11:12", text);
    }

    @Test
    public void testDateISO() {
        TimeZone timeZone = TimeZone.getTimeZone("GMT");
        Calendar cal = Calendar.getInstance(timeZone);
        cal.set(2002, 1, 23);
        String text = DateUtils.format(cal.getTime(),
                DateUtils.ISO8601_DATE_PATTERN);
        assertEquals("2002-02-23", text);
    }

    @Test
    public void testTimeISODate() {
        // make sure that elapsed time in set via date works
        TimeZone timeZone = TimeZone.getTimeZone("GMT+1");
        Calendar cal = Calendar.getInstance(timeZone);
        cal.set(2002, 1, 23, 21, 11, 12);
        String text = DateUtils.format(cal.getTime(),
                DateUtils.ISO8601_TIME_PATTERN);
        assertEquals("20:11:12", text);
    }

    @Test
    public void testTimeISO() {
        // make sure that elapsed time in ms works
        long ms = (20 * 3600 + 11 * 60 + 12) * 1000;
        String text = DateUtils.format(ms,
                DateUtils.ISO8601_TIME_PATTERN);
        assertEquals("20:11:12", text);
    }

    @Test
    public void testPhaseOfMoon() {
        TimeZone timeZone = TimeZone.getTimeZone("GMT");
        Calendar cal = Calendar.getInstance(timeZone);
        // should be full moon
        cal.set(2002, 2, 27);
        assertEquals(4, DateUtils.getPhaseOfMoon(cal));
        // should be new moon
        cal.set(2002, 2, 12);
        assertEquals(0, DateUtils.getPhaseOfMoon(cal));
    }

    @Test
    public void testLenientDateTime() throws ParseException {
        assertEquals(1488622499999L,
                DateUtils.parseLenientDateTime("2017-03-04 15:14:59.999 +0500").getTime());
        assertEquals(1488622499999L,
                DateUtils.parseLenientDateTime("2017-03-04T15:14:59.999+05:00").getTime());
        assertEquals(1488622499999L,
                DateUtils.parseLenientDateTime("2017-03-04 10:14:59.999").getTime());
        assertEquals(1488622499999L,
                DateUtils.parseLenientDateTime("2017-03-04T10:14:59.999Z").getTime());
        assertEquals(1488622499000L,
                DateUtils.parseLenientDateTime("2017-03-04 00:14:59 -10").getTime());
        assertEquals(1488622440000L,
                DateUtils.parseLenientDateTime("2017-03-04t00:14-10").getTime());
        assertEquals(1488622499999L, DateUtils.parseLenientDateTime("1488622499999").getTime());
    }

    @Test
    public void testLenientDateTimeUsStyle() throws ParseException {
        ZoneId zone = ZoneId.systemDefault();
        LocalDateTime morning = LocalDateTime.of(2017, 3, 4, 10, 14);
        LocalDateTime evening = morning.plusHours(12);
        assertEquals(morning.atZone(zone).toInstant().toEpochMilli(),
                DateUtils.parseLenientDateTime("03/04/2017 10:14 AM").getTime());
        assertEquals(morning.plusSeconds(59).atZone(zone).toInstant().toEpochMilli(),
                DateUtils.parseLenientDateTime("03/04/2017 10:14:59 AM").getTime());
        assertEquals(evening.atZone(zone).toInstant().toEpochMilli(),
                DateUtils.parseLenientDateTime("03/04/2017 10:14 PM").getTime());
        assertEquals(evening.plusSeconds(59).atZone(zone).toInstant().toEpochMilli(),
                DateUtils.parseLenientDateTime("03/04/2017 10:14:59 PM").getTime());
        assertEquals(morning.plusMonths(4).atZone(zone).toInstant().toEpochMilli(),
                DateUtils.parseLenientDateTime("07/04/2017 10:14 AM").getTime());
    }

    @Test(expected = ParseException.class)
    public void testMalformedLenientDateTime() throws ParseException {
        DateUtils.parseLenientDateTime("not a date");
    }
}
