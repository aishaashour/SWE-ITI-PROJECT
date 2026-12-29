package com.gym.backend;

import com.gym.backend.classes.Attendance;
import com.gym.backend.classes.AttendanceRepository;
import com.gym.backend.classes.GymClass;
import com.gym.backend.classes.GymClassRepository;
import com.gym.backend.gym.Gym;
import com.gym.backend.gym.GymRepository;
import com.gym.backend.membership.Membership;
import com.gym.backend.membership.MembershipRepository;
import com.gym.backend.membership.MembershipStatus;
import com.gym.backend.membership.Subscription;
import com.gym.backend.membership.SubscriptionPlan;
import com.gym.backend.membership.SubscriptionPlanRepository;
import com.gym.backend.membership.SubscriptionRepository;
import com.gym.backend.membership.SubscriptionStatus;
import com.gym.backend.user.Administrator;
import com.gym.backend.user.AdministratorRepository;
import com.gym.backend.user.Client;
import com.gym.backend.user.ClientRepository;
import com.gym.backend.user.Coach;
import com.gym.backend.user.CoachRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Transactional
class SchemaConstraintTests {

    private static final LocalDate TODAY = LocalDate.of(2027, 1, 1);
    private static final LocalDateTime TEN = TODAY.atTime(10, 0);

    @Autowired AdministratorRepository administrators;
    @Autowired CoachRepository coaches;
    @Autowired ClientRepository clients;
    @Autowired GymRepository gyms;
    @Autowired MembershipRepository memberships;
    @Autowired SubscriptionPlanRepository plans;
    @Autowired SubscriptionRepository subscriptions;
    @Autowired GymClassRepository classes;
    @Autowired AttendanceRepository attendance;

    private Administrator admin;
    private Coach coach;
    private Client client;
    private Gym gymA;
    private Gym gymB;

    @BeforeEach
    void setUp() {
        admin = administrators.save(new Administrator("Admin", "admin@test.local", "hash", "1"));
        coach = coaches.save(new Coach("Coach", "coach@test.local", "hash", "2"));
        client = clients.save(new Client("Client", "client@test.local", "hash", "3"));
        gymA = gyms.save(new Gym("A", "Cairo", "1", "a@test.local", admin));
        gymB = gyms.save(new Gym("B", "Giza", "2", "b@test.local", admin));
    }

    @Test
    void emailIsUniqueIgnoringCase() {
        assertThatThrownBy(() -> clients.saveAndFlush(new Client("Other", "CLIENT@test.local", "hash", "4")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void onlyOneNonRemovedMembershipPerGym() {
        memberships.save(new Membership(client, gymA, TODAY));

        assertThatThrownBy(() -> memberships.save(new Membership(client, gymA, TODAY)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void removedMembershipStaysAsHistory() {
        Membership old = new Membership(client, gymA, TODAY);
        old.setStatus(MembershipStatus.REMOVED);
        memberships.save(old);
        memberships.save(new Membership(client, gymA, TODAY));

        assertThat(memberships.findAllByClientId(client.getId())).hasSize(2);
    }

    @Test
    void subscriptionsOfOneMembershipCannotOverlap() {
        Membership membership = memberships.save(new Membership(client, gymA, TODAY));
        SubscriptionPlan plan = plans.save(new SubscriptionPlan(gymA, "Monthly", 30, BigDecimal.TEN));
        Subscription first = subscriptions.save(
                new Subscription(membership, plan, TODAY, SubscriptionStatus.ACTIVE));

        assertThat(first.getEndDate()).isEqualTo(TODAY.plusDays(29));
        assertThatThrownBy(() -> subscriptions.save(
                new Subscription(membership, plan, first.getEndDate(), SubscriptionStatus.SCHEDULED)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void planFromAnotherGymIsRejected() {
        Membership membership = memberships.save(new Membership(client, gymA, TODAY));
        SubscriptionPlan otherPlan = plans.save(new SubscriptionPlan(gymB, "Monthly", 30, BigDecimal.TEN));

        assertThatThrownBy(() -> subscriptions.save(
                new Subscription(membership, otherPlan, TODAY, SubscriptionStatus.ACTIVE)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void checkInToAnotherGymsClassIsRejected() {
        Membership membership = memberships.save(new Membership(client, gymA, TODAY));
        GymClass inB = classes.save(new GymClass(gymB, coach, "Yoga", TEN, TEN.plusHours(1), 10));

        assertThatThrownBy(() -> attendance.save(Attendance.classCheckIn(membership, inB)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void coachCannotOverlapAcrossGyms() {
        classes.save(new GymClass(gymA, coach, "Yoga", TEN, TEN.plusHours(1), 10));

        assertThatThrownBy(() -> classes.save(
                new GymClass(gymB, coach, "Boxing", TEN.plusMinutes(30), TEN.plusHours(2), 10)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void queryForOneGymNeverReturnsAnotherGymsData() {
        GymClass inA = classes.save(new GymClass(gymA, coach, "Yoga", TEN, TEN.plusHours(1), 10));

        assertThat(classes.findByIdAndGymId(inA.getId(), gymB.getId())).isEmpty();
        assertThat(classes.findAllByGymId(gymB.getId())).isEmpty();
        assertThat(classes.findAllByGymId(gymA.getId())).containsExactly(inA);
    }

    @Test
    void classesOfARemovedCoachNeedReassignment() {
        gymA.getCoaches().add(coach);
        GymClass yoga = classes.save(new GymClass(gymA, coach, "Yoga", TEN, TEN.plusHours(1), 10));
        assertThat(classes.findNeedingReassignment(gymA.getId(), TEN.minusDays(1))).isEmpty();

        gymA.getCoaches().remove(coach);

        assertThat(classes.findNeedingReassignment(gymA.getId(), TEN.minusDays(1))).containsExactly(yoga);
    }
}
