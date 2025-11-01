package com.example.Chatbot.Service;

import com.example.Chatbot.Model.Company;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.stereotype.Service;
import java.io.IOException;
import java.time.LocalDateTime;

@Service
public class WebScrapingService {

    public Company scrapeCompanyInfo(String url) {
        try {
            Document doc = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                    .timeout(10000)
                    .get();

            Company company = new Company();
            company.setUrl(url);
            company.setLastUpdated(LocalDateTime.now());

            // Extract company name from title or h1
            String name = extractCompanyName(doc, url);
            company.setName(name);

            // Extract description
            String description = extractDescription(doc);
            company.setDescription(description);

            // Extract other information
            company.setIndustry(extractIndustry(doc));
            company.setHeadquarters(extractHeadquarters(doc));
            company.setFounded(extractFounded(doc));
            company.setEmployees(extractEmployees(doc));
            company.setRecruitmentInfo(extractRecruitmentInfo(doc, url));

            return company;

        } catch (IOException e) {
            throw new RuntimeException("Failed to scrape company information: " + e.getMessage());
        }
    }

    private String extractCompanyName(Document doc, String url) {
        // Try different selectors for company name
        String name = extractText(doc, "h1");
        if (name.isEmpty()) {
            name = doc.title();
        }
        if (name.isEmpty()) {
            // Extract from URL domain
            name = url.replaceAll("https?://", "").replaceAll("www\\.", "").split("\\.")[0];
        }
        return name.length() > 100 ? name.substring(0, 100) : name;
    }

    private String extractDescription(Document doc) {
        String description = extractText(doc, "meta[name=description]", "content");
        if (description.isEmpty()) {
            description = extractText(doc, ".description, .about, .company-description");
        }
        return description.length() > 500 ? description.substring(0, 500) : description;
    }

    private String extractIndustry(Document doc) {
        return extractText(doc, ".industry, .sector, .business-type");
    }

    private String extractHeadquarters(Document doc) {
        return extractText(doc, ".headquarters, .location, .address");
    }

    private String extractFounded(Document doc) {
        return extractText(doc, ".founded, .established, .year");
    }

    private String extractEmployees(Document doc) {
        return extractText(doc, ".employees, .team-size, .workforce");
    }

    private String extractRecruitmentInfo(Document doc, String url) {
        StringBuilder recruitmentInfo = new StringBuilder();

        // Look for careers/jobs related information
        String careers = extractText(doc, ".careers, .jobs, .recruitment, .hiring");
        if (!careers.isEmpty()) {
            recruitmentInfo.append("Careers: ").append(careers).append(". ");
        }

        // Check for careers page link
        Element careersLink = doc.selectFirst("a[href*=career], a[href*=job], a[href*=recruitment]");
        if (careersLink != null) {
            recruitmentInfo.append("Careers Page: ").append(careersLink.attr("abs:href")).append(". ");
        }

        return recruitmentInfo.toString();
    }

    private String extractText(Document doc, String selector) {
        Element element = doc.selectFirst(selector);
        return element != null ? element.text().trim() : "";
    }

    private String extractText(Document doc, String selector, String attr) {
        Element element = doc.selectFirst(selector);
        return element != null ? element.attr(attr).trim() : "";
    }
}