package entity;

import com.vladmihalcea.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.Type;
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
@ToString
public class TestQuestion {
    @Id
    @UuidGenerator
    @Column(updatable = false, nullable = false, columnDefinition = "UUID")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "test_id")
    @ToString.Exclude
    private Test test;

    @Column(nullable = false)
    private String description;

    @Type(JsonType.class)
    @Column(nullable = false, columnDefinition = "jsonb", name = "answers")
    private List<String> answers;

    @Column(nullable = false, columnDefinition = "jsonb", name = "right_answer_indexes")
    @Type(JsonType.class)
    private List<Integer> rightAnswerIndexes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private QuestionType type;
}
