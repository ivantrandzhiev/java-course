public class HashtagExtractor {

    public static boolean isValidCharacter(char a) {
        return (a >= 'a' && a <= 'z') ||
                (a >= 'A' && a <= 'Z') ||
                (a >= '0' && a <= '9');
    }

    public static boolean isFound(String[] result, String currentWord, int counter) {
        for (int i = 0; i < counter; i++) {
            if (currentWord.equals(result[i])) return true;
        }

        return false;
    }

    public static String[] extractHashtags(String post) {

        if (post == null || post.isEmpty()) {
            return new String[0];
        }

        String[] result = new String[post.length()];
        int counter = 0;
        String currentWord = "";

        for (int i = 0; i < post.length(); i++) {
            char ch = post.charAt(i);
            if (ch == '#') {
                if (i >= post.length() - 1) {
                    break;
                } else {
                    i++;
                }
                ch = post.charAt(i);

                while (isValidCharacter(ch)) {
                    currentWord += ch;
                    if (i >= post.length() - 1) {
                        break;
                    } else {
                        i++;
                    }
                    ch = post.charAt(i);
                }

                i--;
                currentWord = currentWord.toLowerCase();

                if (!currentWord.isEmpty() && !isFound(result, currentWord, counter)) {
                    result[counter] = currentWord;
                    counter++;
                }

                currentWord = "";
            }
        }

        String[] finalResult = new String[counter];
        System.arraycopy(result, 0, finalResult, 0, counter);

        return finalResult;
    }

}
