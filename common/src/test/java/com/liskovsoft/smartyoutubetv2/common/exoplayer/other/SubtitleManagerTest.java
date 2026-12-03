package com.liskovsoft.smartyoutubetv2.common.exoplayer.other;

import com.google.android.exoplayer2.text.Cue;
import com.google.android.exoplayer2.ui.SubtitleView;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.util.ReflectionHelpers;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class SubtitleManagerTest {
    private SubtitleView mView;
    private SubtitleManager mManager;

    @Before
    public void setUp() {
        mView = new SubtitleView(RuntimeEnvironment.getApplication());
        mManager = new SubtitleManager(mView);
    }

    @Test
    public void captionWithTrailingWhitespaceIsDisplayed() {
        assertDisplayed("زیرنویس فارسی \n", "زیرنویس فارسی");
    }

    @Test
    public void laterCueCanRepeatTheEntirePreviousCaption() {
        assertDisplayed("Exactly.", "Exactly.");
        assertDisplayed("Exactly.", "Exactly.");
    }

    @Test
    public void rollingCueKeepsNewTextAndDropsOnlyTheRepeatedFirstLine() {
        assertDisplayed("First line", "First line");
        assertDisplayed("First line\nSecond line", "Second line");
        assertDisplayed("Second line continues", "Second line continues");
    }

    @Test
    public void clearingCuesAlsoClearsRollingCaptionHistory() {
        assertDisplayed("First line", "First line");
        mManager.onCues(Collections.emptyList());
        assertDisplayed("First line\nSecond line", "First line\nSecond line");
    }

    private void assertDisplayed(String input, String expected) {
        mManager.onCues(Collections.singletonList(new Cue(input)));
        List<Cue> cues = ReflectionHelpers.getField(mView, "cues");
        assertEquals(1, cues.size());
        assertEquals(expected, cues.get(0).text.toString());
    }
}
