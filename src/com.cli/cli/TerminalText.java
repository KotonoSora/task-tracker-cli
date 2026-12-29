package cli;

public final class TerminalText {

    private TerminalText() {
    }

    public static String sanitize(String value) {
        return sanitize(value, false);
    }

    public static String sanitizeMessage(String value) {
        return sanitize(value, true);
    }

    private static String sanitize(String value, boolean keepNewlines) {
        if (value == null) {
            return "";
        }

        StringBuilder result = new StringBuilder(value.length());

        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);

            if (keepNewlines && c == '\n') {
                result.append(c);
                continue;
            }

            if (Character.isISOControl(c)
                    || Character.getType(c) == Character.FORMAT) {
                String hex = Integer.toHexString(c);
                result.append("\\u");
                result.append("0".repeat(4 - hex.length()));
                result.append(hex);
            } else {
                result.append(c);
            }
        }

        return result.toString();
    }
}
