package io.github.logeshlodi.testng.challenges;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import org.testng.annotations.Test;

import jakarta.mail.Message;
import jakarta.mail.Multipart;
import jakarta.mail.Part;
import jakarta.mail.Session;
import jakarta.mail.internet.InternetAddress;

/**
 * Checks the e-mail {@link SendEmailReportExample} would send, without sending it: no mail server, no
 * password, no mailbox. Testing the part you own and leaving the network out is how you test code
 * that talks to outside systems (here SMTP) in CI.
 *
 * <p>Dec 2026: added so the e-mail lesson runs in the offline suite. Before, it was a {@code main()}
 * that no suite ran.
 */
public class SendEmailReportTest {

	@Test
	public void buildsTheReportMail() throws Exception {
		Path report = Files.createDirectories(Path.of("target", "mail-test")).resolve("emailable-report.html");
		Files.writeString(report, "<html><body>Tests run: 3, Failures: 0</body></html>");

		Session session = Session.getInstance(new Properties()); // no host: nothing can be sent
		Message reportMail = SendEmailReportExample.buildMessage(session, "ci@example.com", "team@example.com",
				"Test Report", "Report is attached.", report.toString());

		assertThat(reportMail.getSubject()).isEqualTo("Test Report");
		assertThat(reportMail.getFrom()).containsExactly(new InternetAddress("ci@example.com"));
		assertThat(reportMail.getRecipients(Message.RecipientType.TO)).containsExactly(new InternetAddress("team@example.com"));

		Multipart parts = (Multipart) reportMail.getContent();
		assertThat(parts.getCount()).isEqualTo(2);
		assertThat(parts.getBodyPart(0).getContent()).isEqualTo("Report is attached.");
		assertThat(parts.getBodyPart(1).getDisposition()).isEqualTo(Part.ATTACHMENT);
		assertThat(parts.getBodyPart(1).getFileName()).isEqualTo("emailable-report.html");

		// The whole message as it would travel over SMTP (MIME text).
		ByteArrayOutputStream rawMessage = new ByteArrayOutputStream();
		reportMail.saveChanges();
		reportMail.writeTo(rawMessage);
		assertThat(rawMessage.toString()).contains("Subject: Test Report", "emailable-report.html");
	}
}
