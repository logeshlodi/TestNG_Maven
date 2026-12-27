package io.github.logeshlodi.testng.challenges;

import java.io.File;
import java.io.IOException;
import java.util.Date;
import java.util.Properties;

import io.github.logeshlodi.testng.config.Settings;
import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Multipart;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;

/**
 * Sends the TestNG emailable report by e-mail after a run.
 *
 * <p>What changed and why:
 * <ul>
 *   <li>The SMTP user, password and addresses come from the environment (see {@link Settings}).
 *       A password typed into source code is readable by anyone who can see the repo, forever.</li>
 *   <li>javax.mail moved to Jakarta Mail ({@code jakarta.mail}); Angus Mail is its implementation.</li>
 *   <li>The report path is relative to the project, not a path on one person's laptop.</li>
 * </ul>
 *
 * <p>For Gmail, turn on 2-step verification and create an <em>app password</em>; normal account
 * passwords are refused by Gmail's SMTP server.
 *
 * <pre>
 * export SMTP_USER=you@example.com
 * export SMTP_PASSWORD=your-app-password
 * export REPORT_MAIL_TO=team@example.com
 * then run main() from the IDE after "mvn test" has written the report
 * </pre>
 *
 * <p>Dec 2026: building the message is split from sending it, so {@code SendEmailReportTest} can
 * check the subject, recipient and attachment in the offline suite without any mail server. The
 * real send still only runs when you call {@code main()} yourself with your own settings.
 *
 * <p>Enterprise note: CI servers (GitHub Actions, Jenkins, Azure DevOps) usually publish reports as
 * build artifacts or post to chat instead of e-mailing them, which avoids storing SMTP secrets at all.
 */
public class SendEmailReportExample {

	public static void sendEmailWithAttachments(String host, String port, final String userName,
			final String password, String toAddress, String subject, String message, String... attachFiles)
			throws MessagingException, IOException {

		Properties properties = new Properties();
		properties.put("mail.smtp.host", host);
		properties.put("mail.smtp.port", port);
		properties.put("mail.smtp.auth", "true");
		properties.put("mail.smtp.starttls.enable", "true");

		Authenticator authenticator = new Authenticator() {
			@Override
			protected PasswordAuthentication getPasswordAuthentication() {
				return new PasswordAuthentication(userName, password);
			}
		};
		Session session = Session.getInstance(properties, authenticator);

		Transport.send(buildMessage(session, userName, toAddress, subject, message, attachFiles));
	}

	/**
	 * Builds the e-mail without sending it: the body as HTML and each file as an attachment.
	 * {@code SendEmailReportTest} checks this part offline, so no mail server or mailbox is needed.
	 */
	public static Message buildMessage(Session session, String from, String toAddress, String subject,
			String message, String... attachFiles) throws MessagingException, IOException {
		Message email = new MimeMessage(session);
		email.setFrom(new InternetAddress(from));
		email.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toAddress));
		email.setSubject(subject);
		email.setSentDate(new Date());

		MimeBodyPart body = new MimeBodyPart();
		body.setContent(message, "text/html; charset=UTF-8");

		Multipart multipart = new MimeMultipart();
		multipart.addBodyPart(body);

		for (String filePath : attachFiles) {
			MimeBodyPart attachment = new MimeBodyPart();
			attachment.attachFile(new File(filePath));
			multipart.addBodyPart(attachment);
		}

		email.setContent(multipart);
		return email;
	}

	public static void main(String[] args) throws Exception {
		if (!Settings.allPresent("SMTP_USER", "SMTP_PASSWORD", "REPORT_MAIL_TO")) {
			System.out.println("Set SMTP_USER, SMTP_PASSWORD and REPORT_MAIL_TO to send the report.");
			return;
		}

		String report = Settings.get("REPORT_PATH", "target/surefire-reports/emailable-report.html");
		sendEmailWithAttachments(
				Settings.get("SMTP_HOST", "smtp.gmail.com"),
				Settings.get("SMTP_PORT", "587"),
				Settings.get("SMTP_USER"),
				Settings.get("SMTP_PASSWORD"),
				Settings.get("REPORT_MAIL_TO"),
				"Test Report",
				"Report is attached.",
				report);
		System.out.println("Email sent with " + report);
	}
}
