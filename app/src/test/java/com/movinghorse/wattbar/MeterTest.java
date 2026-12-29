package com.movinghorse.wattbar;
import org.junit.Test;
import static org.junit.Assert.*;

public class MeterTest {
    @Test public void honorMilliUnitsOnlyOnConfirmedDevice() {
        assertEquals(3.06,Meter.watts(4446,Meter.microamps("FLC-AN00",689,4538)),0.005);
        assertEquals(-657000,Meter.microamps("FLC-AN00",-657,4535));
        assertEquals(657,Meter.microamps("other",657,4535));
        assertEquals(657,Meter.microamps("FLC-AN00",657,4535000));
        assertEquals(Integer.MIN_VALUE,Meter.microamps("FLC-AN00",Integer.MIN_VALUE,4535));
    }
    @Test public void convertBatteryUnits() {
        assertEquals(6.59, Meter.watts(4442,1483000), 0.005);
        assertEquals(10, Meter.watts(4000,-2500000), 0.0001);
        assertEquals(0, Meter.watts(4000,0), 0);
        assertTrue(Double.isNaN(Meter.watts(0,1000)));
        assertTrue(Double.isNaN(Meter.watts(4000,Integer.MIN_VALUE)));
        assertTrue(Double.isNaN(Meter.watts(4000,Integer.MAX_VALUE)));
    }
    @Test public void rollingWindowDropsPeakAndKeepsZero() {
        Meter m = new Meter();
        m.add(0,1,2,100);
        for(int i=1;i<=60;i++) m.add(1000*i,1,2,i);
        assertEquals(60,m.size);
        assertEquals(30.5,m.mean,0);
        assertEquals(60,m.peak,0);
        m.add(61000,2,2,0);
        m.add(62000,2,2,Double.NaN);
        assertEquals(0,m.mean,0);
        m.add(63000,2,2,4);
        assertEquals(2,m.mean,0);
        m.add(64000,2,5,1);
        assertEquals(1,m.size);
        m.add(67000,2,5,Double.NaN);
        assertTrue(Double.isNaN(m.peak));
        m.add(65000,2,5,3);
        assertEquals(1,m.size);
    }
}
