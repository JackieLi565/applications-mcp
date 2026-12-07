package ca.jackielhx.tool;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import ca.jackielhx.model.Company;
import ca.jackielhx.repository.CompanyRepository;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ListCompanyToolTest {

    @Autowired
    private ListCompanyTool tool;

    @Autowired
    private CompanyRepository companies;

    @Test
    void listCompaniesSortsByName() {
        companies.save(new Company("Zeta"));
        companies.save(new Company("acme"));
        companies.save(new Company("Beta"));

        assertThat(tool.listCompanies()).containsExactly("acme", "Beta", "Zeta");
    }
}
