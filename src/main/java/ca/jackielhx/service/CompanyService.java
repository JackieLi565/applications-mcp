package ca.jackielhx.service;

import java.util.List;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpTool.McpAnnotations;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ca.jackielhx.model.Company;
import ca.jackielhx.repository.CompanyRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CompanyService {

    private final CompanyRepository companies;

    @McpTool(name = "list_companies", description = "List the names of all known companies. Reuse these names to stay consistent with existing entries.", annotations = @McpAnnotations(readOnlyHint = true, destructiveHint = false, idempotentHint = true, openWorldHint = false))
    @Transactional(readOnly = true)
    public List<String> listCompanies() {
        return companies.findAll(Sort.by("name")).stream()
                .map(Company::getName)
                .toList();
    }
}
