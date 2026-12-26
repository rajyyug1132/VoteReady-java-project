package voteready.service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;

import voteready.exception.AnswerException;

/** Sends the question to the VoteReady web server, which asks the Gemini model. */
public class OnlineAnswerSource implements AnswerSource {
    private static final String KEY = "\"answer\":\"";
    private final String address;

    public OnlineAnswerSource(String address) {
        this.address = address;
    }

    @Override
    public String getName() {
        return "VoteReady AI (Gemini)";
    }

    @Override
    public String answer(String question) throws AnswerException {
        try {
            HttpURLConnection connection = (HttpURLConnection) URI.create(address)
                    .toURL().openConnection();
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(20000);
            connection.setDoOutput(true);
            try (OutputStream out = connection.getOutputStream()) {
                out.write(("{\"question\":\"" + escape(question) + "\"}")
                        .getBytes(StandardCharsets.UTF_8));
            }
            if (connection.getResponseCode() != 200) {
                throw new AnswerException("The server returned code "
                        + connection.getResponseCode() + ".");
            }
            StringBuilder body = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                    connection.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    body.append(line);
                }
            }
            return completeSentences(readAnswer(body.toString()));
        } catch (IOException e) {
            throw new AnswerException("The server is not reachable.", e);
        }
    }

    /**
     * The server limits the length of an answer, so the last sentence can be incomplete.
     * This removes an incomplete last sentence. It keeps lists as they are. If no sentence
     * is complete, it throws an exception, and the next answer source gets the question.
     */
    static String completeSentences(String text) throws AnswerException {
        String lastLine = text.substring(text.lastIndexOf('\n') + 1);
        if (text.matches("(?s).*[.!?)\"]") || lastLine.startsWith("- ")) {
            return text;
        }
        for (int i = text.length() - 2; i > 0; i--) {
            boolean end = ".!?".indexOf(text.charAt(i)) >= 0;
            if (end && Character.isWhitespace(text.charAt(i + 1))) {
                return text.substring(0, i + 1);
            }
        }
        throw new AnswerException("The server reply is not complete.");
    }

    static String escape(String text) {
        StringBuilder out = new StringBuilder();
        for (char c : text.toCharArray()) {
            if (c == '"' || c == '\\') {
                out.append('\\').append(c);
            } else {
                out.append(c < ' ' ? ' ' : c);
            }
        }
        return out.toString();
    }

    /** Reads the text of the "answer" field from the JSON reply. */
    static String readAnswer(String json) throws AnswerException {
        int start = json.indexOf(KEY);
        if (start < 0) {
            throw new AnswerException("The server reply has no answer.");
        }
        StringBuilder out = new StringBuilder();
        for (int i = start + KEY.length(); i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '"') {
                return out.toString().replace("**", "").replace("\n* ", "\n- ").trim();
            }
            if (c == '\\' && i + 1 < json.length()) {
                char next = json.charAt(++i);
                if (next == 'n') {
                    out.append('\n');
                } else if (next == 't') {
                    out.append(' ');
                } else if (next == 'u' && i + 4 < json.length()) {
                    out.append((char) Integer.parseInt(json.substring(i + 1, i + 5), 16));
                    i += 4;
                } else if (next != 'r') {
                    out.append(next);
                }
            } else {
                out.append(c);
            }
        }
        throw new AnswerException("The server reply is not complete.");
    }
}
