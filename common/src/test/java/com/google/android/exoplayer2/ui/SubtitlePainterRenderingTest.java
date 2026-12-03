package com.google.android.exoplayer2.ui;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Typeface;
import android.text.StaticLayout;

import com.google.android.exoplayer2.text.CaptionStyleCompat;
import com.google.android.exoplayer2.text.Cue;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.util.ReflectionHelpers;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class SubtitlePainterRenderingTest {
    @Test
    public void lightBackgroundKeepsItsAlphaWithTextShadow() {
        assertBackgroundAlpha(CaptionStyleCompat.EDGE_TYPE_DROP_SHADOW, 38);
    }

    @Test
    public void youtubeBackgroundIsPaintedOnceWithTextOutline() {
        assertBackgroundAlpha(CaptionStyleCompat.EDGE_TYPE_OUTLINE, 64);
    }

    private void assertBackgroundAlpha(int edgeType, int alpha) {
        Bitmap bitmap = Bitmap.createBitmap(640, 360, Bitmap.Config.ARGB_8888);
        SubtitlePainter painter = new SubtitlePainter(RuntimeEnvironment.getApplication());
        CaptionStyleCompat style = new CaptionStyleCompat(
                Color.WHITE, Color.argb(alpha, 0, 0, 0), Color.TRANSPARENT,
                edgeType, Color.BLACK, Typeface.DEFAULT);
        painter.draw(new Cue("Test subtitle"), false, false, style,
                32, Cue.DIMEN_UNSET, 0.1f, new Canvas(bitmap), 0, 0, 640, 360);

        StaticLayout layout = ReflectionHelpers.getField(painter, "textLayout");
        int left = ReflectionHelpers.getField(painter, "textLeft");
        int top = ReflectionHelpers.getField(painter, "textTop");
        int padding = ReflectionHelpers.getField(painter, "textPaddingX");
        assertTrue(padding > 1);
        // Padding is outside the glyphs. It must retain the requested background alpha.
        int x = left + (int) layout.getLineLeft(0) - padding + 1;
        int y = top + layout.getLineBaseline(0);
        assertEquals(alpha, Color.alpha(bitmap.getPixel(x, y)));
    }
}
