
package com.example.Chatbot.Service;

import com.example.Chatbot.Model.Company;
import com.example.Chatbot.Repository.CompanyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.time.Duration;
import java.util.Optional;

@Service
public class CompanyService {

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private WebScrapingService webScrapingService;

    public Company getOrCreateCompany(String url) {
        Optional<Company> existingCompany = companyRepository.findByUrl(url);

        if (existingCompany.isPresent()) {
            Company company = existingCompany.get();
            // Refresh data if it's older than 24 hours
            if (Duration.between(company.getLastUpdated(), LocalDateTime.now()).toHours() > 24) {
                return refreshCompanyData(company);
            }
            return company;
        } else {
            // Create new company by scraping
            Company company = webScrapingService.scrapeCompanyInfo(url);
            return companyRepository.save(company);
        }
    }

    private Company refreshCompanyData(Company company) {
        try {
            Company updatedCompany = webScrapingService.scrapeCompanyInfo(company.getUrl());
            updatedCompany.setId(company.getId());
            return companyRepository.save(updatedCompany);
        } catch (Exception e) {
            // Return existing data if refresh fails
            return company;
        }
    }
}