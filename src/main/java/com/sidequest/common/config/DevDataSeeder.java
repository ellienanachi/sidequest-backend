package com.sidequest.common.config;

import com.sidequest.Daugdaug.entity.Category;
import com.sidequest.Daugdaug.entity.Profile;
import com.sidequest.Daugdaug.entity.Quest;
import com.sidequest.Daugdaug.entity.QuestEnums.QuestStatus;
import com.sidequest.Daugdaug.entity.StudentVerification;
import com.sidequest.Daugdaug.entity.UserEnums.QuestSize;
import com.sidequest.Daugdaug.entity.UserEnums.Role;
import com.sidequest.Daugdaug.entity.UserEnums.Status;
import com.sidequest.Daugdaug.entity.Users;
import com.sidequest.Daugdaug.entity.VerificationEnums.VerificationStatus;
import com.sidequest.Daugdaug.repository.CategoryRepository;
import com.sidequest.Daugdaug.repository.ProfileRepository;
import com.sidequest.Daugdaug.repository.QuestRepository;
import com.sidequest.Daugdaug.repository.StudentVerificationRepository;
import com.sidequest.Daugdaug.repository.UsersRepository;
import com.sidequest.DelaCruz.entity.QuestAcceptance;
import com.sidequest.DelaCruz.repository.QuestAcceptanceRepository;
import com.sidequest.Sanchez.admin.entity.Report;
import com.sidequest.Sanchez.admin.entity.ReportTargetType;
import com.sidequest.Sanchez.admin.repository.ReportRepository;
import com.sidequest.Sanchez.community.entity.GuildRank;
import com.sidequest.Sanchez.community.entity.Message;
import com.sidequest.Sanchez.community.entity.Review;
import com.sidequest.Sanchez.community.repository.GuildRankRepository;
import com.sidequest.Sanchez.community.repository.MessageRepository;
import com.sidequest.Sanchez.community.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

// Sample data so every page has something to show (runs with the "dev", "mysql" and "supabase" profiles).
// On Supabase it only runs once: it skips when the users table already has rows.
// Names and quests follow the Figma prototype. It uses everyone's real entities:
// Hynes's Users, Profile, Quest and StudentVerification, Riley's QuestAcceptance, and Objective 5's tables.
// Full name used for @Profile because Hynes's entity is also called Profile.
@Component
@org.springframework.context.annotation.Profile({"dev", "mysql", "supabase"})
@RequiredArgsConstructor
public class DevDataSeeder implements CommandLineRunner {

	// Every sample account logs in with this password (Hynes's POST /api/accounts/login).
	// Only for local testing: it's hashed with BCrypt like a real sign-up.
	private static final String SAMPLE_PASSWORD = "sidequest123";

	private final UsersRepository userRepository;
	private final ProfileRepository profileRepository;
	private final GuildRankRepository guildRankRepository;
	private final CategoryRepository categoryRepository;
	private final QuestRepository questRepository;
	private final QuestAcceptanceRepository acceptanceRepository;
	private final ReviewRepository reviewRepository;
	private final StudentVerificationRepository verificationRepository;
	private final ReportRepository reportRepository;
	private final MessageRepository messageRepository;
	private final PasswordEncoder passwordEncoder;

	@Override
	@Transactional
	public void run(String... args) {
		// Skip if already seeded (e.g. after a DevTools restart).
		if (userRepository.count() > 0) {
			return;
		}

		String passwordHash = passwordEncoder.encode(SAMPLE_PASSWORD);
		Users juan = createUser("juan.delacruz@cit.edu", passwordHash, "Juan Dela Cruz", "BSIT", 3, "CCS Building", 95);
		Users mary = createUser("mary.mendoza@cit.edu", passwordHash, "Mary Mendoza", "BSIT", 3, "CCS Building", 40);
		Users carlo = createUser("carlo.dizon@cit.edu", passwordHash, "Carlo Dizon", "BSCS", 2, "Library", 175);
		Users bea = createUser("bea.cruz@cit.edu", passwordHash, "Bea Cruz", "BSIT", 1, "Library", 0);
		Users paolo = createUser("paolo.reyes@cit.edu", passwordHash, "Paolo Reyes", "BSEMC", 4, "Gym", 320);
		Users jamie = createUser("jamie.lim@cit.edu", passwordHash, "Jamie Lim", "BSCS", 3, "Canteen", 520);
		Users admin = createUser("admin@cit.edu", passwordHash, "SideQuest Admin", null, 0, null, 0);
		admin.setRole(Role.ADMIN);

		// Student ID checks (Objective 1). Juan's was approved by the admin; Nico just registered,
		// so his account is PENDING and his ID is waiting in the admin's queue.
		createVerification(juan, "/uploads/ids/juan.jpg", VerificationStatus.APPROVED, admin);
		Users nico = createUser("nico.santos@cit.edu", passwordHash, "Nico Santos", "BSIT", 1, "CCS Building", 0);
		nico.setStatus(Status.PENDING);
		createVerification(nico, "/uploads/ids/nico.jpg", VerificationStatus.PENDING, null);

		// Sample rank points (the last number above), as if earned before today, so every rank
		// shows up: Bea is a Recruit, Mary a Page, Juan a Squire (rank 3 of 6, like the Figma
		// profile), Carlo a Knight, Paolo a Champion and Jamie a Legend.

		// Juan's meter matches the Figma profile: 8 / 10.
		juan.setEnergy(8);

		Category printing = createCategory("Printing");
		Category tutoring = createCategory("Tutoring");
		Category errands = createCategory("Errands");
		Category equipment = createCategory("Equipment");
		Category techHelp = createCategory("Tech Help");
		Category eventHelp = createCategory("Event Help");

		createQuest(mary, techHelp, "Technical personnel needed!",
				"We are looking for technical personnel willing to support us during the opening week, "
						+ "in alliance with the SSG. Setting up laptops, projectors and sound.",
				300, "CCS Building", 4, QuestStatus.OPEN);
		createQuest(carlo, tutoring, "Peer tutor needed!",
				"Looking for a peer tutor for Data Structures: linked lists, stacks and queues before our long quiz.",
				150, "Library", 3, QuestStatus.OPEN);
		createQuest(bea, printing, "Printing help needed!",
				"We need someone to print 3 copies of our 20-page group report and bring them to room 301.",
				50, "Library", 1, QuestStatus.OPEN);
		Quest eventHelpers = createQuest(paolo, eventHelp, "Event helpers needed!",
				"Help set up chairs, booths and decorations for the CCS week opening program. Half a day.",
				400, "Gym", 5, QuestStatus.OPEN);
		createQuest(jamie, techHelp, "Poster designer needed!",
				"Need a clean poster for ITS week. I will send the text and logo, you send a print-ready file.",
				200, "Online", 2, QuestStatus.OPEN);
		createQuest(bea, equipment, "Borrow a scientific calculator",
				"Lending me a scientific calculator for tomorrow's Physics exam. I will return it right after.",
				40, "Canteen", 1, QuestStatus.OPEN);

		// Waiting for admin review, so it is not on the board yet.
		createQuest(juan, errands, "Moving boxes help",
				"Help me carry 6 boxes from the dorm to the CCS org room.",
				60, "CCS Building", 2, QuestStatus.PENDING);
		// Also waiting, but against the rules, so the admin has one to reject (Objective 5).
		// Bea spent 1 energy posting it, which comes back if it's rejected.
		createQuest(bea, tutoring, "Answer my online quiz for me",
				"I have a graded online quiz in Physics tonight. Answer it for me and send me the screenshots.",
				80, "Online", 1, QuestStatus.PENDING);
		bea.setEnergy(9);

		// Carlo's request was accepted and the quest is in progress (Riley's statuses).
		Quest tutorQuest = createQuest(juan, tutoring, "Tutor for Data Structures",
				"One review session on trees and graphs before the finals.",
				180, "Library", 3, QuestStatus.ACCEPTED);
		QuestAcceptance acceptance = createAcceptance(tutorQuest, carlo, "in_progress");

		// Finished quests with reviews, so profiles have reviews to show (Objective 5).
		// The rank points above already count these, so no points are added here.
		QuestAcceptance thesisPrint = completeQuest(mary, juan, printing, "Print my thesis draft",
				"Print and bind 2 copies of my 80-page thesis draft.", 120, "CCS Building");
		createReview(thesisPrint, mary, 5, "Fast and neat, even bound it for me. Thank you!");
		createReview(thesisPrint, juan, 4, "Clear instructions and paid right away.");

		QuestAcceptance tripod = completeQuest(paolo, juan, equipment, "Borrow a tripod",
				"Need a camera tripod for our video shoot this afternoon.", 50, "Gym");
		createReview(tripod, paolo, 4, "Returned on time and in good shape.");

		QuestAcceptance debugging = completeQuest(juan, jamie, techHelp, "Help me fix my Spring Boot error",
				"My app won't start because of a database error. Help me find out why.", 150, "Online");
		createReview(debugging, juan, 5, "Found the problem in 10 minutes and explained it well.");
		createReview(debugging, jamie, 3, "Okay, but the quest description was missing some details.");

		// Cancelled after Juan was accepted, so its chat is closed (read-only) on the Messages page.
		Quest charger = createQuest(bea, equipment, "Borrow a USB-C charger",
				"My laptop is at 5% and I have a presentation at 1 PM. I need a USB-C charger for an hour.",
				30, "Library", 1, QuestStatus.CANCELLED);
		createAcceptance(charger, juan, "cancelled");

		Quest debuggingQuest = findQuest(debugging);
		Quest thesisQuest = findQuest(thesisPrint);

		// Chats for the Messages page (Objective 5). read = false leaves it unread for the other person.
		// Juan has 1 unread from Carlo (the same disagreement as Carlo's dispute report below), and Jamie
		// has 1 unread from Juan. The tutoring chat is seeded last so it tops Juan's list (newest first).
		// The tripod quest has no messages yet, so it shows as an empty chat. The charger chat is closed.
		createMessage(charger, juan, "I have one! Where are you in the library?", true);
		createMessage(charger, bea, "Sorry, my blockmate lent me hers. I'm cancelling the quest.", true);
		createMessage(debuggingQuest, juan, "My app won't start. It says it can't connect to the database.", true);
		createMessage(debuggingQuest, jamie, "Your database password in application.properties was wrong. Fixed it, try again.", true);
		createMessage(debuggingQuest, juan, "It works now, thank you!", false);
		createMessage(thesisQuest, mary, "Two copies, bound, by Friday please.", true);
		createMessage(thesisQuest, juan, "Done! Both copies are at the CCS lobby.", true);
		createMessage(tutorQuest, carlo, "Hi Juan! I accepted your Data Structures quest. When are you free for the review session?", true);
		createMessage(tutorQuest, juan, "Thanks Carlo! Thursday after 3 PM works for me.", true);
		createMessage(tutorQuest, carlo, "Library 2nd floor then? I'll bring practice problems on trees and graphs.", true);
		createMessage(tutorQuest, juan, "Can we do it online at midnight instead? I'm busy that day.", true);
		createMessage(tutorQuest, carlo, "That's not what we agreed. I'll ask an admin to look at this.", false);

		// Quest Reposting (Objective 2): Mary's thesis print went well, so she posted it again for the final copy.
		Quest finalPrint = createQuest(mary, printing, "Print my thesis draft",
				"Print and bind 2 copies of my 80-page thesis draft.", 120, "CCS Building", 6, QuestStatus.OPEN);
		finalPrint.setRepostedFrom(thesisQuest);

		// Reports for the admin's moderation queue (Objective 5): a quest report, a dispute about
		// Juan's tutoring quest that Carlo accepted, and a user report the admin already resolved.
		createReport(bea, ReportTargetType.QUEST, eventHelpers.getId(),
				"The post says half a day, but the quest giver told me it's the whole day for the same reward.", null);
		createReport(carlo, ReportTargetType.ACCEPTANCE, acceptance.getId(),
				"We agreed to meet at the library, but the quest giver now wants the session online at midnight.", null);
		createReport(mary, ReportTargetType.USER, jamie.getId(),
				"Kept messaging me after I said I already found someone for my quest.", admin);
	}

	private void createMessage(Quest quest, Users sender, String body, boolean read) {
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
	private void createReport(Users reporter, ReportTargetType targetType, int targetId, String reason, Users resolvedBy) {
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

	// Riley's QuestAcceptance stores plain ids and a status text.
	private QuestAcceptance createAcceptance(Quest quest, Users adventurer, String status) {
		QuestAcceptance acceptance = new QuestAcceptance();
		acceptance.setQuestId(quest.getId());
		acceptance.setAdventurerId(adventurer.getId());
		acceptance.setStatus(status);
		return acceptanceRepository.save(acceptance);
	}

	// A quest that is already done: the quest is COMPLETED and the acceptance "completed".
	private QuestAcceptance completeQuest(Users giver, Users adventurer, Category category, String title,
			String description, int reward, String location) {
		Quest quest = createQuest(giver, category, title, description, reward, location, -3, QuestStatus.COMPLETED);
		return createAcceptance(quest, adventurer, "completed");
	}

	private Quest findQuest(QuestAcceptance acceptance) {
		return questRepository.findById(acceptance.getQuestId()).orElseThrow();
	}

	private void createReview(QuestAcceptance acceptance, Users reviewer, int rating, String comment) {
		Review review = new Review();
		review.setAcceptance(acceptance);
		review.setReviewer(reviewer);
		review.setRating(rating);
		review.setComment(comment);
		reviewRepository.save(review);
	}

	private void createVerification(Users user, String idPhotoUrl, VerificationStatus status, Users reviewer) {
		StudentVerification verification = new StudentVerification();
		verification.setUsers(user);
		verification.setIdPhotoUrl(idPhotoUrl);
		verification.setStatus(status);
		verification.setSubmittedAt(LocalDateTime.now().minusDays(2));
		if (reviewer != null) {
			verification.setReviewedBy(reviewer);
			verification.setReviewedAt(LocalDateTime.now().minusDays(1));
		}
		verificationRepository.save(verification);
	}

	private Users createUser(String email, String passwordHash, String fullName, String program,
			int yearLevel, String preferredLocation, int rankPoints) {
		Users user = new Users();
		user.setEmail(email);
		user.setPassword(passwordHash);
		user.setFullName(fullName);
		user.setStatus(Status.ACTIVE); // already verified
		user.setEnergy(10);
		user.setEnergyUpdatedAt(LocalDateTime.now());
		user.setPreferredLocation(preferredLocation);
		userRepository.save(user);

		Profile profile = new Profile();
		profile.setUsers(user);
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

	// The size follows the reward, the same rule as Hynes's QuestService.sizeForReward.
	private Quest createQuest(Users poster, Category category, String title, String description,
			int reward, String location, int daysUntilDeadline, QuestStatus status) {
		Quest quest = new Quest();
		quest.setPoster(poster);
		quest.setCategory(category);
		quest.setTitle(title);
		quest.setDescription(description);
		quest.setSize(reward <= 100 ? QuestSize.SMALL : reward <= 350 ? QuestSize.MEDIUM : QuestSize.LARGE);
		quest.setReward(reward);
		quest.setLocation(location);
		quest.setDeadline(LocalDateTime.of(LocalDate.now().plusDays(daysUntilDeadline), LocalTime.of(17, 0)));
		quest.setStatus(status);
		quest.setCreatedAt(LocalDateTime.now());
		return questRepository.save(quest);
	}
}
