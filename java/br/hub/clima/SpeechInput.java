package br.hub.clima;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.speech.RecognizerIntent;
import android.widget.Toast;
import java.util.ArrayList;

public final class SpeechInput {
    public static final int REQUEST = 442;
    private SpeechInput() {}

    public static boolean listen(Activity owner, String prompt) {
        Intent voice = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        voice.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        voice.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pt-BR");
        voice.putExtra(RecognizerIntent.EXTRA_PROMPT, prompt);
        voice.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1);
        try {
            owner.startActivityForResult(voice, REQUEST);
            return true;
        } catch (ActivityNotFoundException | SecurityException ex) {
            Toast.makeText(owner,"Ative um serviço de reconhecimento de voz em português no Android.",Toast.LENGTH_LONG).show();
            return false;
        }
    }
    public static String result(int resultCode, Intent data) {
        if(resultCode != Activity.RESULT_OK || data == null) return "";
        ArrayList<String> alternatives = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
        if(alternatives == null || alternatives.isEmpty() || alternatives.get(0) == null) return "";
        return alternatives.get(0).trim();
    }
}
