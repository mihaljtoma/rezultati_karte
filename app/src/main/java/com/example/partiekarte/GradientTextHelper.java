package com.example.partiekarte;

import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.text.SpannableString;
import android.text.TextPaint;
import android.text.style.ForegroundColorSpan;
import android.widget.TextView;

public class GradientTextHelper {

    public static void setGradientText(TextView textView, String text, int startColor, int endColor) {
        // Create a SpannableString with the text
        SpannableString spannableString = new SpannableString(text);

        // Set a solid color to the SpannableString (this color will be used when the gradient cannot be applied)
        spannableString.setSpan(new ForegroundColorSpan(textView.getCurrentTextColor()), 0, spannableString.length(), 0);

        // Create a LinearGradient
        Shader shader = new LinearGradient(100, 0, 80, textView.getTextSize(),
                new int[]{textView.getResources().getColor(startColor), textView.getResources().getColor(endColor)},
                null, Shader.TileMode.CLAMP);

        // Apply the shader to the text paint
        TextPaint textPaint = textView.getPaint();
        textPaint.setShader(shader);

        // Set the SpannableString to the TextView
        textView.setText(spannableString);
    }
}