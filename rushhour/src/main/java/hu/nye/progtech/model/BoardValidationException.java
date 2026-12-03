package hu.nye.progtech.model;

public class BoardValidationException extends IllegalArgumentException {

    private static final long serialVersionUID = 1L;

    private final String subjectId;
    private final String relatedId;
    private final HeroCar heroCar;

    public BoardValidationException(
            String message,
            String subjectId,
            String relatedId
    ) {
        this(message, subjectId, relatedId, null);
    }

    public BoardValidationException(String message, HeroCar heroCar) {
        this(message, null, null, heroCar);
    }

    private BoardValidationException(
            String message,
            String subjectId,
            String relatedId,
            HeroCar heroCar
    ) {
        super(message);
        this.subjectId = subjectId;
        this.relatedId = relatedId;
        this.heroCar = heroCar;
    }

    public String subjectId() {
        return subjectId;
    }

    public String relatedId() {
        return relatedId;
    }

    public HeroCar heroCar() {
        return heroCar;
    }
}
