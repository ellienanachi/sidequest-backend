package com.sidequest.common.config;

import com.sidequest.Daugdaug.account.entity.Profile;
import com.sidequest.Daugdaug.account.entity.Role;
import com.sidequest.Daugdaug.account.entity.StudentVerification;
import com.sidequest.Daugdaug.account.entity.User;
import com.sidequest.Daugdaug.account.entity.UserStatus;
import com.sidequest.Daugdaug.account.entity.VerificationStatus;
import com.sidequest.Daugdaug.account.repository.ProfileRepository;
import com.sidequest.Daugdaug.account.repository.StudentVerificationRepository;
import com.sidequest.Daugdaug.account.repository.UserRepository;
import com.sidequest.Sanchez.admin.entity.Report;
import com.sidequest.Sanchez.admin.entity.ReportTargetType;
import com.sidequest.Sanchez.admin.repository.ReportRepository;
import com.sidequest.Sanchez.community.entity.GuildRank;
import com.sidequest.Sanchez.community.entity.Message;
import com.sidequest.Sanchez.community.entity.Review;
import com.sidequest.Sanchez.community.repository.GuildRankRepository;
import com.sidequest.Sanchez.community.repository.MessageRepository;
import com.sidequest.Sanchez.community.repository.ReviewRepository;
import com.sidequest.Daugdaug.quest.entity.Category;
import com.sidequest.Daugdaug.quest.entity.Quest;
import com.sidequest.Daugdaug.quest.entity.QuestSize;
import com.sidequest.Daugdaug.quest.entity.QuestStatus;
import com.sidequest.Daugdaug.quest.repository.CategoryRepository;
import com.sidequest.Daugdaug.quest.repository.QuestRepository;
import com.sidequest.DelaCruz.transaction.entity.AcceptanceStatus;
import com.sidequest.DelaCruz.transaction.entity.QuestAcceptance;
import com.sidequest.DelaCruz.transaction.repository.QuestAcceptanceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

// Sample data so every page has something to show (runs with the "dev", "mysql" and "supabase" profiles).
// On Supabase it only runs once: it skips when the users table already has rows.
// Names and quests follow the Figma prototype; rewards follow the workbook's size ranges.
// Full name used for @Profile because our entity is also called Profile.
@Component
@org.springframework.context.annotation.Profile({"dev", "mysql", "supabase"})
@RequiredArgsConstructor
public class DevDataSeeder implements CommandLineRunner {

	// Obvious placeholder. Real hashing (BCrypt) comes with Spring Security.
	private static final String PLACEHOLDER_HASH = "CHANGE_ME";

	private final UserRepository userRepository;
	private final ProfileRepository profileRepository;
	private final GuildRankRepository guildRankRepository;
	private final CategoryRepository categoryRepository;
	private final QuestRepository questRepository;
	private final QuestAcceptanceRepository acceptanceRepository;
	private final ReviewRepository reviewRepository;
	private final StudentVerificationRepository verificationRepository;
	private final ReportRepository reportRepository;
	private final MessageRepository messageRepository;

	@Override
	@Transactional
	public void run(String... args) {
		// Skip if already seeded (e.g. after a DevTools restart).
		if (userRepository.count() > 0) {
			return;
		}

		User juan = createUser("juan.delacruz@cit.edu", "22-1001-101", "Juan Dela Cruz", "BSIT", 3, "CCS Building", 95);
		User mary = createUser("mary.mendoza@cit.edu", "22-1002-102", "Mary Mendoza", "BSIT", 3, "CCS Building", 40);
		User carlo = createUser("carlo.dizon@cit.edu", "23-1003-103", "Carlo Dizon", "BSCS", 2, "Library", 175);
		User bea = createUser("bea.cruz@cit.edu", "24-1004-104", "Bea Cruz", "BSIT", 1, "Library", 0);
		User paolo = createUser("paolo.reyes@cit.edu", "21-1005-105", "Paolo Reyes", "BSEMC", 4, "Gym", 320);
		User jamie = createUser("jamie.lim@cit.edu", "22-1006-106", "Jamie Lim", "BSCS", 3, "Canteen", 520);
		User admin = createUser("admin@cit.edu", "00-0000-001", "SideQuest Admin", null, null, null, 0);
		admin.setRole(Role.ADMIN);

		// Student ID checks (Objective 1). Juan's was approved by the admin; Nico just registered,
		// so his account is PENDING and his ID is waiting in the admin's queue.
		createVerification(juan, "/uploads/ids/22-1001-101.jpg", VerificationStatus.APPROVED, admin);
		User nico = createUser("nico.santos@cit.edu", "25-1007-107", "Nico Santos", "BSIT", 1, "CCS Building", 0);
		nico.setStatus(UserStatus.PENDING);
		createVerification(nico, "/uploads/ids/25-1007-107.jpg", VerificationStatus.PENDING, null);

		// Sample rank points (the last number above), as if earned before today, so every rank
		// shows up: Bea is a Recruit, Mary a Page, Juan a Squire (rank 3 of 6, like the Figma
		// profile), Carlo a Knight, Paolo a Champion and Jamie a Legend.

		// Juan's meter matches the Figma profile: 8 / 10, next energy in 24 minutes.
		juan.setEnergy(8);
		juan.setEnergyUpdatedAt(LocalDateTime.now().minusMinutes(6));

		Category printing = createCategory("Printing");
		Category tutoring = createCategory("Tutoring");
		Category errands = createCategory("Errands");
		Category equipment = createCategory("Equipment");
		Category techHelp = createCategory("Tech Help");
		Category eventHelp = createCategory("Event Help");

		createQuest(mary, techHelp, "Technical personnel needed!",
				"We are looking for technical personnel willing to support us during the opening week, "
						+ "in alliance with the SSG. Setting up laptops, projectors and sound.",
				QuestSize.LARGE, "300", "CCS Building", 4, QuestStatus.OPEN);
		createQuest(carlo, tutoring, "Peer tutor needed!",
				"Looking for a peer tutor for Data Structures: linked lists, stacks and queues before our long quiz.",
				QuestSize.MEDIUM, "150", "Library", 3, QuestStatus.OPEN);
		createQuest(bea, printing, "Printing help needed!",
				"We need someone to print 3 copies of our 20-page group report and bring them to room 301.",
				QuestSize.SMALL, "50", "Library", 1, QuestStatus.OPEN);
		Quest eventHelpers = createQuest(paolo, eventHelp, "Event helpers needed!",
				"Help set up chairs, booths and decorations for the CCS week opening program. Half a day.",
				QuestSize.LARGE, "400", "Gym", 5, QuestStatus.OPEN);
		createQuest(jamie, techHelp, "Poster designer needed!",
				"Need a clean poster for ITS week. I will send the text and logo, you send a print-ready file.",
				QuestSize.MEDIUM, "200", "Online", 2, QuestStatus.OPEN);
		createQuest(bea, equipment, "Borrow a scientific calculator",
				"Lending me a scientific calculator for tomorrow's Physics exam. I will return it right after.",
				QuestSize.SMALL, "40", "Canteen", 1, QuestStatus.OPEN);

		// Waiting for admin review, so it is not on the board yet.
		createQuest(juan, errands, "Moving boxes help",
				"Help me carry 6 boxes from the dorm to the CCS org room.",
				QuestSize.SMALL, "60", "CCS Building", 2, QuestStatus.PENDING);
		// Also waiting, but against the rules, so the admin has one to reject (Objective 5).
		// Bea spent 1 energy posting it, which comes back if it's rejected.
		createQuest(bea, tutoring, "Answer my online quiz for me",
				"I have a graded online quiz in Physics tonight. Answer it for me and send me the screenshots.",
				QuestSize.SMALL, "80", "Online", 1, QuestStatus.PENDING);
		bea.setEnergy(9);

		// Already taken by Carlo, so it shows as in progress.
		Quest tutorQuest = createQuest(juan, tutoring, "Tutor for Data Structures",
				"One review session on trees and graphs before the finals.",
				QuestSize.MEDIUM, "180", "Library", 3, QuestStatus.IN_PROGRESS);
		QuestAcceptance acceptance = new QuestAcceptance();
		acceptance.setQuest(tutorQuest);
		acceptance.setAdventurer(carlo);
		acceptanceRepository.save(acceptance);

		// Finished quests with reviews, so profiles have reviews to show (Objective 5).
		// Stand-in data: the real accept -> fund -> complete flow is Objective 4.
		// The rank points above already count these, so no points are added here.
		QuestAcceptance thesisPrint = completeQuest(mary, juan, printing, "Print my thesis draft",
				"Print and bind 2 copies of my 80-page thesis draft.", QuestSize.MEDIUM, "120", "CCS Building");
		createReview(thesisPrint, mary, 5, "Fast and neat, even bound it for me. Thank you!");
		createReview(thesisPrint, juan, 4, "Clear instructions and paid right away.");

		QuestAcceptance tripod = completeQuest(paolo, juan, equipment, "Borrow a tripod",
				"Need a camera tripod for our video shoot this afternoon.", QuestSize.SMALL, "50", "Gym");
		createReview(tripod, paolo, 4, "Returned on time and in good shape.");

		QuestAcceptance debugging = completeQuest(juan, jamie, techHelp, "Help me fix my Spring Boot error",
				"My app won't start because of a database error. Help me find out why.", QuestSize.MEDIUM, "150", "Online");
		createReview(debugging, juan, 5, "Found the problem in 10 minutes and explained it well.");
		createReview(debugging, jamie, 3, "Okay, but the quest description was missing some details.");

		// Cancelled after Juan accepted it, so its chat is closed (read-only) on the Messages page.
		Quest charger = createQuest(bea, equipment, "Borrow a USB-C charger",
				"My laptop is at 5% and I have a presentation at 1 PM. I need a USB-C charger for an hour.",
				QuestSize.SMALL, "30", "Library", 1, QuestStatus.CANCELLED);
		QuestAcceptance chargerChat = new QuestAcceptance();
		chargerChat.setQuest(charger);
		chargerChat.setAdventurer(juan);
		chargerChat.setStatus(AcceptanceStatus.CANCELLED);
		acceptanceRepository.save(chargerChat);

		// Chats for the Messages page (Objective 5). read = false leaves it unread for the other person.
		// Juan has 1 unread from Carlo (the same disagreement as Carlo's dispute report below), and Jamie
		// has 1 unread from Juan. The tutoring chat is seeded last so it tops Juan's list (newest first).
		// The tripod quest has no messages yet, so it shows as an empty chat. The charger chat is closed.
		createMessage(charger, juan, "I have one! Where are you in the library?", true);
		createMessage(charger, bea, "Sorry, my blockmate lent me hers. I'm cancelling the quest.", true);
		createMessage(debugging.getQuest(), juan, "My app won't start. It says it can't connect to the database.", true);
		createMessage(debugging.getQuest(), jamie, "Your database password in application.properties was wrong. Fixed it, try again.", true);
		createMessage(debugging.getQuest(), juan, "It works now, thank you!", false);
		createMessage(thesisPrint.getQuest(), mary, "Two copies, bound, by Friday please.", true);
		createMessage(thesisPrint.getQuest(), juan, "Done! Both copies are at the CCS lobby.", true);
		createMessage(tutorQuest, carlo, "Hi Juan! I accepted your Data Structures quest. When are you free for the review session?", true);
		createMessage(tutorQuest, juan, "Thanks Carlo! Thursday after 3 PM works for me.", true);
		createMessage(tutorQuest, carlo, "Library 2nd floor then? I'll bring practice problems on trees and graphs.", true);
		createMessage(tutorQuest, juan, "Can we do it online at midnight instead? I'm busy that day.", true);
		createMessage(tutorQuest, carlo, "That's not what we agreed. I'll ask an admin to look at this.", false);

		// Quest Reposting (Objective 2): Mary's thesis print went well, so she posted it again for the final copy.
		Quest finalPrint = createQuest(mary, printing, "Print my thesis draft",
				"Print and bind 2 copies of my 80-page thesis draft.", QuestSize.MEDIUM, "120", "CCS Building", 6, QuestStatus.OPEN);
		finalPrint.setRepostedFrom(thesisPrint.getQuest());

		// Reports for the admin's moderation queue (Objective 5): a quest report, a dispute about
		// Juan's tutoring quest that Carlo accepted, and a user report the admin already resolved.
		createReport(bea, ReportTargetType.QUEST, eventHelpers.getId(),
				"The post says half a day, but the quest giver told me it's the whole day for the same reward.", null);
		createReport(carlo, ReportTargetType.ACCEPTANCE, acceptance.getId(),
				"We agreed to meet at the library, but the quest giver now wants the session online at midnight.", null);
		createReport(mary, ReportTargetType.USER, jamie.getId(),
				"Kept messaging me after I said I already found someone for my quest.", admin);
	}

	private void createMessage(Quest quest, User sender, String body, boolean read) {
		Message message = new Message();
		message.setQuest(quest);
		message.setSender(sender);
		message.setBody(body);
		if (read) {
			message.setReadAt(LocalDateTime.now());
		}
		messageRepository.save(message);
	}

	// resolvedBy null = still OPEN; otherwise the admin already resolved it.
	private void createReport(User reporter, ReportTargetType targetType, Long targetId, String reason, User resolvedBy) {
		Report report = new Report();
		report.setReporter(reporter);
		report.setTargetType(targetType);
		report.setTargetId(targetId);
		report.setReason(reason);
		if (resolvedBy != null) {
			report.resolve(resolvedBy);
		}
		reportRepository.save(report);
	}

	// A quest that is already done: the quest and the acceptance are both COMPLETED.
	private QuestAcceptance completeQuest(User giver, User adventurer, Category category, String title,
			String description, QuestSize size, String reward, String location) {
		Quest quest = createQuest(giver, category, title, description, size, reward, location, -3, QuestStatus.COMPLETED);
		QuestAcceptance acceptance = new QuestAcceptance();
		acceptance.setQuest(quest);
		acceptance.setAdventurer(adventurer);
		acceptance.setStatus(AcceptanceStatus.COMPLETED);
		acceptance.setCompletedAt(LocalDateTime.now().minusDays(3));
		return acceptanceRepository.save(acceptance);
	}

	private void createReview(QuestAcceptance acceptance, User reviewer, int rating, String comment) {
		Review review = new Review();
		review.setAcceptance(acceptance);
		review.setReviewer(reviewer);
		review.setRating(rating);
		review.setComment(comment);
		reviewRepository.save(review);
	}

	private void createVerification(User user, String idPhotoUrl, VerificationStatus status, User reviewer) {
		StudentVerification verification = new StudentVerification();
		verification.setUser(user);
		verification.setIdPhotoUrl(idPhotoUrl);
		// Save first so submittedAt is filled in, then review it the same way the admin endpoint does.
		verificationRepository.save(verification);
		LocalDateTime reviewedAt = LocalDateTime.now(); // just after submittedAt
		if (status == VerificationStatus.APPROVED) {
			verification.approve(reviewer, reviewedAt);
		} else if (status == VerificationStatus.REJECTED) {
			verification.reject(reviewer, reviewedAt);
		}
	}

	private User createUser(String email, String studentId, String fullName, String program,
			Integer yearLevel, String preferredLocation, int rankPoints) {
		User user = new User();
		user.setEmail(email);
		user.setStudentId(studentId);
		user.setFullName(fullName);
		user.setPasswordHash(PLACEHOLDER_HASH);
		user.setStatus(UserStatus.ACTIVE); // already verified
		user.setPreferredLocation(preferredLocation);
		userRepository.save(user);

		Profile profile = new Profile();
		profile.setUser(user);
		profile.setProgram(program);
		profile.setYearLevel(yearLevel);
		profileRepository.save(profile);

		// Starts as a Recruit with 0 points; addPoints moves the title up to match.
		GuildRank rank = new GuildRank();
		rank.setUser(user);
		rank.addPoints(rankPoints);
		guildRankRepository.save(rank);
		return user;
	}

	private Category createCategory(String name) {
		Category category = new Category();
		category.setName(name);
		return categoryRepository.save(category);
	}

	private Quest createQuest(User poster, Category category, String title, String description,
			QuestSize size, String reward, String location, int daysUntilDeadline, QuestStatus status) {
		Quest quest = new Quest();
		quest.setPoster(poster);
		quest.setCategory(category);
		quest.setTitle(title);
		quest.setDescription(description);
		quest.setSize(size);
		quest.setReward(new BigDecimal(reward));
		quest.setLocation(location);
		quest.setDeadline(LocalDateTime.of(LocalDate.now().plusDays(daysUntilDeadline), LocalTime.of(17, 0)));
		quest.setStatus(status);
		return questRepository.save(quest);
	}
}
