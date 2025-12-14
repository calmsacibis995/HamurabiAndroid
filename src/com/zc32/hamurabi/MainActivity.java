/*
 * HamurabiDroid - A modern Java rewrite of the original text-based game for Android.
 * Copyright (c) 2025 Stefanos Stefanidis. All rights reserved.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

/*
 * File:
 * MainActivity.java
 *
 * Description:
 * Main Android app entry point.
 *
 * Author:
 * zerocool32
 *
 * Created:
 * 2025.12.13
 */

package com.zc32.hamurabi;

import android.app.Activity;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

public class MainActivity extends Activity {
	Engine engine;

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        engine = new Engine(this);

        TextView output = (TextView)findViewById(R.id.output);
        TextView prompt = (TextView)findViewById(R.id.prompt);
        EditText input = (EditText)findViewById(R.id.input);
        Button submit = (Button)findViewById(R.id.submit);

        output.setText(engine.GetPrompt());

        submit.setOnClickListener(v -> {
            String text = input.getText().toString().trim();
            if (text.isEmpty()) return;

            int value;
            try {
                value = Integer.parseInt(text);
            } catch (NumberFormatException e) {
                output.setText(R.string.valid_num_err);
                return;
            }

            String message = engine.SubmitAnswer(value);

            output.setText(message);
            input.setText("");

            if (engine.GetPhase() == Engine.Phase.GAME_OVER) {
                input.setEnabled(false);
                submit.setEnabled(false);
                prompt.setText("");
            } else {
                prompt.setText(engine.GetPrompt());
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();
        if (id == R.id.action_settings) {
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
