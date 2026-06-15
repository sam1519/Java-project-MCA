public class TypingLogic {
    public static Result analyze(String original, String typed, double timeTakenSeconds) {
        String[] originalWords = original.split(" ");
        String[] typedWords = typed.trim().split(" ");

        int correct = 0, mistakes = 0, missing = 0;
        for (int i = 0; i < originalWords.length; i++) {
            if (i >= typedWords.length) {
                missing++;
            } else if (originalWords[i].equals(typedWords[i])) {
                correct++;
            } else {
                mistakes++;
            }
        }

        double accuracy = ((double) correct / originalWords.length) * 100;
        if (timeTakenSeconds <= 0) timeTakenSeconds = 1; // prevent Infinity WPM
        double wpm = (typedWords.length / timeTakenSeconds) * 60;

        return new Result(wpm, accuracy, mistakes, missing);
    }

    // Real-time highlighting
    public static String highlight(String original, String typed) {
        String[] originalWords = original.split(" ");
        String[] typedWords = typed.trim().split(" ");

        StringBuilder sb = new StringBuilder("<html>");
        for (int i = 0; i < originalWords.length; i++) {
            if (i < typedWords.length) {
                if (originalWords[i].equals(typedWords[i])) {
                    sb.append("<span style='color:green;'>").append(originalWords[i]).append("</span> ");
                } else {
                    sb.append("<span style='color:red;'>").append(originalWords[i]).append("</span> ");
                }
            } else {
                sb.append(originalWords[i]).append(" ");
            }
        }
        sb.append("</html>");
        return sb.toString();
    }
}

class Result {
    double wpm;
    double accuracy;
    int mistakes;
    int missing;

    public Result(double wpm, double accuracy, int mistakes, int missing) {
        this.wpm = wpm;
        this.accuracy = accuracy;
        this.mistakes = mistakes;
        this.missing = missing;
    }
}
