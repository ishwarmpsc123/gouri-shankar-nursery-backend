package com.example.SeedsService.Controllers;

import com.example.SeedsService.Dtos.AddSeedDto;
import com.example.SeedsService.Service.SeedService;
import com.example.SeedsService.seeds.Seeds;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/seeds")
@CrossOrigin(origins = "http://localhost:5173")

public class SeedControllers {
    private final SeedService seedService;
    public SeedControllers(SeedService seedService) {
        this.seedService = seedService;
    }
    @PostMapping("/add")
    public String addSeed(@RequestBody AddSeedDto addSeedDto) {
        return seedService.addSeeds(addSeedDto);
    }
    @GetMapping("/getSeed/{id}")
    public Seeds getSeed(@PathVariable("id") Long id) {
        return seedService.getSeeds(id);
    }
    @DeleteMapping("/delete/{id}")
public String deleteSeed(@PathVariable("id") Long id) {
        return seedService.deleteSeeds(id);
}
    @PutMapping("/updateSeed/{id}")
    public String updateSeed(@RequestBody AddSeedDto addSeedDto,@PathVariable("id") Long id) {

        return seedService.updateSeeds(addSeedDto, id);
    }
    @GetMapping("/all")
    public List<Seeds> getAllSeeds() {
        return seedService.getAllSeeds();
    }
}
