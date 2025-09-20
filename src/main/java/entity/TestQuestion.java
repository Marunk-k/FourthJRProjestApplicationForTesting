package entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.type.SqlTypes;
import util.QuestionType;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "test_question")
public class TestQuestion {
    @Id
    @UuidGenerator
    @Column(updatable = false, nullable = false, columnDefinition = "UUID")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    private Test test;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false, columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private List<String> answers;

    @Column(nullable = false, columnDefinition = "jsonb", name = "right_answer_indexes")
    @JdbcTypeCode(SqlTypes.JSON)
    private List<Integer> rightAnswerIndexes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private QuestionType type;
}
