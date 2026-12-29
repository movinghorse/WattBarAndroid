package com.movinghorse.wattbar;

import android.view.View;
import android.widget.Button;
import java.util.ArrayList;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.LooperMode;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=28)
@LooperMode(LooperMode.Mode.PAUSED)
public class MainActivityTest {
    private ArrayList<View> find(MainActivity activity,String label) {
        ArrayList<View> views=new ArrayList<>();
        activity.getWindow().getDecorView().findViewsWithText(views,label,View.FIND_VIEWS_WITH_TEXT);
        return views;
    }

    @Test public void pauseSurvivesBackgroundUntilUserResumes() {
        try (ActivityController<MainActivity> host=Robolectric.buildActivity(MainActivity.class).setup()) {
            MainActivity activity=host.get();
            Button button=(Button)find(activity,"暂停采样").get(0);
            button.performClick();
            host.pause().stop().restart().start().resume();
            assertEquals("继续采样",button.getText().toString());
            assertFalse(find(activity,"读数已冻结").isEmpty());
            button.performClick();
            assertEquals("暂停采样",button.getText().toString());
            assertTrue(find(activity,"读数已冻结").isEmpty());
        }
    }
}
