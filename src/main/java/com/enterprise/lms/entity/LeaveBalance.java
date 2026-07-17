package com.enterprise.lms.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.UUID;

/**
 * Tracks remaining leave balance per leave type for each employee.
 */
@Entity
@Table(name = "leave_balances", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"employee_id", "leave_type"})
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeaveBalance extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @Enumerated(EnumType.STRING)
    @Column(name = "leave_type", nullable = false, length = 50)
    private LeaveType leaveType;

    @Column(name = "allocated_days", nullable = false)
    private double allocatedDays;

    @Column(name = "used_days", nullable = false)
    private double usedDays;

    /**
     * Helper method to calculate available leave balances.
     */
    public double getAvailableDays() {
        return this.allocatedDays - this.usedDays;
    }
}
