package com.example.Chatbot.Service;

import com.example.Chatbot.Model.Company;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ChatService {

    @Autowired
    private CompanyService companyService;

    public String processQuery(String query, String companyUrl) {
        try {
            Company company = companyService.getOrCreateCompany(companyUrl);
            return generateResponse(query.toLowerCase(), company);
        } catch (Exception e) {
            return "Sorry, I couldn't fetch information about this company. Please check the URL and try again.";
        }
    }

    private String generateResponse(String query, Company company) {
        // Basic keyword matching for different types of questions
        if (query.contains("name") || query.contains("company")) {
            return "Company Name: " + company.getName();
        }

        if (query.contains("about") || query.contains("description") || query.contains("what")) {
            return company.getDescription().isEmpty() ?
                    "I couldn't find detailed description about " + company.getName() :
                    company.getDescription();
        }

        if (query.contains("industry") || query.contains("business") || query.contains("sector")) {
            return company.getIndustry().isEmpty() ?
                    "Industry information not available" :
                    "Industry: " + company.getIndustry();
        }

        if (query.contains("location") || query.contains("headquarters") || query.contains("address")) {
            return company.getHeadquarters().isEmpty() ?
                    "Location information not available" :
                    "Headquarters: " + company.getHeadquarters();
        }

        if (query.contains("founded") || query.contains("established") || query.contains("started")) {
            return company.getFounded().isEmpty() ?
                    "Founding information not available" :
                    "Founded: " + company.getFounded();
        }

        if (query.contains("employee") || query.contains("team") || query.contains("workforce")) {
            return company.getEmployees().isEmpty() ?
                    "Employee information not available" :
                    "Employees: " + company.getEmployees();
        }

        if (query.contains("job") || query.contains("career") || query.contains("hiring") ||
                query.contains("recruitment") || query.contains("vacancy") || query.contains("opening")) {
            return company.getRecruitmentInfo().isEmpty() ?
                    "I couldn't find specific recruitment information. Please visit the company's official careers page." :
                    company.getRecruitmentInfo();
        }

        // Default response with company overview
        return generateCompanyOverview(company);
    }

    private String generateCompanyOverview(Company company) {
        StringBuilder overview = new StringBuilder();
        overview.append("Here's what I found about ").append(company.getName()).append(":\n\n");

        if (!company.getDescription().isEmpty()) {
            overview.append("Description: ").append(company.getDescription()).append("\n\n");
        }

        if (!company.getIndustry().isEmpty()) {
            overview.append("Industry: ").append(company.getIndustry()).append("\n");
        }

        if (!company.getHeadquarters().isEmpty()) {
            overview.append("Headquarters: ").append(company.getHeadquarters()).append("\n");
        }

        if (!company.getFounded().isEmpty()) {
            overview.append("Founded: ").append(company.getFounded()).append("\n");
        }

        if (!company.getEmployees().isEmpty()) {
            overview.append("Employees: ").append(company.getEmployees()).append("\n");
        }

        overview.append("\nYou can ask me specific questions about careers, jobs, location, etc.");

        return overview.toString();
    }
}
