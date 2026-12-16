package user;

// Thrown when the AI tutor cannot give an answer,
// e.g. no API key, no internet, wrong key, or too many requests.
public class AIServiceException extends Exception {
    public AIServiceException(String message) {
        super(message);
    }
}
