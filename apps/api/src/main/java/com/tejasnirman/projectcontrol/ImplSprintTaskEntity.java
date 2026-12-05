package com.tejasnirman.projectcontrol;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "implementation_sprint_tasks")
@IdClass(ImplSprintTaskEntity.SprintTaskId.class)
public class ImplSprintTaskEntity {
    @Id
    @Column(name = "sprint_id")
    private UUID sprintId;

    @Id
    @Column(name = "task_id")
    private UUID taskId;

    public UUID getSprintId() { return sprintId; }
    public void setSprintId(UUID sprintId) { this.sprintId = sprintId; }
    public UUID getTaskId() { return taskId; }
    public void setTaskId(UUID taskId) { this.taskId = taskId; }

    public static class SprintTaskId implements Serializable {
        private UUID sprintId;
        private UUID taskId;

        public SprintTaskId() {}
        public SprintTaskId(UUID sprintId, UUID taskId) {
            this.sprintId = sprintId;
            this.taskId = taskId;
        }
        @Override public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof SprintTaskId that)) return false;
            return Objects.equals(sprintId, that.sprintId) && Objects.equals(taskId, that.taskId);
        }
        @Override public int hashCode() { return Objects.hash(sprintId, taskId); }
    }
}
