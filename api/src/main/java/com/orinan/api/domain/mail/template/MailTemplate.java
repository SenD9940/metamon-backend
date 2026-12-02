package com.orinan.api.domain.mail.template;

import java.net.URI;
import java.util.Objects;

import org.springframework.web.util.HtmlUtils;

public class MailTemplate {

    public static String simpleText(String message) {
        return render(message, "");
    }

    public static String linkTo(String message, String link, String buttonText) {
        URI uri = URI.create(Objects.requireNonNull(link, "link"));
        String scheme = uri.getScheme();

        if ((! "https".equalsIgnoreCase(scheme) && ! "http".equalsIgnoreCase(scheme))
                || uri.getHost() == null || uri.getRawUserInfo() != null) {
            throw new IllegalArgumentException("메일 링크는 유효한 HTTP(S) URL이어야 합니다.");
        }

        String action = """
                <table role="presentation" border="0" cellpadding="0" cellspacing="0"
                       style="margin-top:24px;">
                    <tr>
                        <td bgcolor="#2457EA" style="border-radius:8px;">
                            <a href="%s"
                               style="display:inline-block;padding:13px 20px;color:#ffffff;
                                      font-size:15px;font-weight:700;line-height:22px;
                                      text-decoration:none;">
                                %s
                            </a>
                        </td>
                    </tr>
                </table>
                """.formatted(escape(uri.toASCIIString()), escape(buttonText));

        return render(message, action);
    }

    private static String render(String message, String action) {
        String body = escape(message)
                .replace("\r\n", "\n")
                .replace('\r', '\n')
                .replace("\n", "<br>\n");

        return """
                <!doctype html>
                <html lang="ko">
                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                    <title>ORINAN</title>
                </head>
                <body style="margin:0;padding:0;background-color:#f3f6fb;">
                    <table role="presentation" width="100%%" border="0" cellpadding="0"
                           cellspacing="0" bgcolor="#f3f6fb">
                        <tr>
                            <td align="center" style="padding:32px 16px;">
                                <!--[if mso]>
                                <table role="presentation" width="560" align="center"
                                       border="0" cellpadding="0" cellspacing="0">
                                    <tr><td>
                                <![endif]-->
                                <table role="presentation" width="100%%" border="0" cellpadding="0"
                                       cellspacing="0" bgcolor="#ffffff"
                                       style="max-width:560px;border:1px solid #e2e8f0;
                                              border-radius:12px;">
                                    <tr>
                                        <td style="padding:28px 28px 24px;
                                                   font-family:Arial,'Malgun Gothic',sans-serif;
                                                   font-size:24px;font-weight:800;
                                                   letter-spacing:2px;color:#111827;">
                                            <span>ORI</span><span style="color:#2457ea;">NAN</span>
                                        </td>
                                    </tr>
                                    <tr>
                                        <td style="padding:0 28px 30px;color:#172033;
                                                   font-family:Arial,'Malgun Gothic',sans-serif;
                                                   font-size:16px;line-height:26px;">
                                            %s
                                            %s
                                        </td>
                                    </tr>
                                </table>
                                <!--[if mso]>
                                    </td></tr>
                                </table>
                                <![endif]-->
                            </td>
                        </tr>
                    </table>
                </body>
                </html>
                """.formatted(body, action);
    }

    private static String escape(String value) {
        return HtmlUtils.htmlEscape(Objects.requireNonNull(value), "UTF-8");
    }
}