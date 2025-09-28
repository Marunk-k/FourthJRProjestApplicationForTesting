package entity;

import com.vladmihalcea.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.UuidGenerator;
import enums.QuestionType;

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

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "test_id", nullable = false)
    @ToString.Exclude
    private Test test;

    @Column(nullable = false)
    private String description;

    @Type(JsonType.class)
    @Column(name = "answers", columnDefinition = "jsonb", nullable = false)
    private List<String> answers;

    @Type(JsonType.class)
    @Column(name = "right_answer_indexes", columnDefinition = "jsonb", nullable = false)
    private List<Integer> rightAnswerIndexes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private QuestionType type;
}
