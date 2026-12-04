package ca.jackielhx.service;

import java.util.List;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpTool.McpAnnotations;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ca.jackielhx.model.Location;
import ca.jackielhx.repository.LocationRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class LocationService {

    private final LocationRepository locations;

    @McpTool(name = "list_locations", description = "List the names of all known locations. Reuse these names to stay consistent with existing entries.", annotations = @McpAnnotations(readOnlyHint = true, destructiveHint = false, idempotentHint = true, openWorldHint = false))
    @Transactional(readOnly = true)
    public List<String> listLocations() {
        return locations.findAll(Sort.by("name")).stream()
                .map(Location::getName)
                .toList();
    }
}
