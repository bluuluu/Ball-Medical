package com.example.app;

import android.content.Context;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Button;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;

public abstract class AbstractEntry extends CardView {
    protected LinearLayout parent;
    private LinearLayout content;
    protected Button leftButton, rightButton;
    public AbstractEntry(@NonNull Context context, LinearLayout parent) {
        super(context);
        this.parent = parent;
        // we create this view so that that buttons can be placed after, then the programmer can put whatever he wants in here with addContent()
        content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);

        this.addView(content);
        

    }

    public void addContent(Context context, View view)
    {
        content.addView(view);
    }

    // OVERWRITE THIS METHOD
    protected void leftButtonCallback()
    {

    }

    // OVERWRITE THIS METHOD
    protected void rightButtonCallback()
    {

    }
}
