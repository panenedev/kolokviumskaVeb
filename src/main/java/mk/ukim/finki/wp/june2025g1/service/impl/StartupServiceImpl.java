package mk.ukim.finki.wp.june2025g1.service.impl;

import lombok.AllArgsConstructor;
import mk.ukim.finki.wp.june2025g1.model.Founder;
import mk.ukim.finki.wp.june2025g1.model.Industry;
import mk.ukim.finki.wp.june2025g1.model.Startup;
import mk.ukim.finki.wp.june2025g1.model.exceptions.InvalidStartupIdException;
import mk.ukim.finki.wp.june2025g1.repository.StartupRepository;
import mk.ukim.finki.wp.june2025g1.service.FounderService;
import mk.ukim.finki.wp.june2025g1.service.StartupService;
import org.hibernate.sql.ast.tree.expression.Star;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;

import static mk.ukim.finki.wp.june2025g1.service.specifications.FieldFilterSpecification.*;

@Service
@AllArgsConstructor
public class StartupServiceImpl implements StartupService {
    private final StartupRepository startupRepository;
    private final FounderService founderService;
    @Override
    public List<Startup> listAll() {
        return this.startupRepository.findAll();
    }

    @Override
    public Startup findById(Long id) {
        return this.startupRepository.findById(id).orElseThrow(InvalidStartupIdException::new);
    }

    @Override
    public Startup create(String name, Double valuation, Integer yearFounded, Industry industry, Long founderId) {
        Founder founder = this.founderService.findById(founderId);
        return this.startupRepository.save(new Startup(name, valuation, yearFounded, industry, founder));
    }

    @Override
    public Startup update(Long id, String name, Double valuation, Integer yearFounded, Industry industry, Long founderId) {
        Startup start = this.startupRepository.findById(id).orElseThrow(InvalidStartupIdException::new);
        Founder founder = this.founderService.findById(founderId);
        start.setName(name);
        start.setValuation(valuation);
        start.setYearFounded(yearFounded);
        start.setIndustry(industry);
        start.setFounder(founder);
        return this.startupRepository.save(start);
    }

    @Override
    public Startup delete(Long id) {
        Startup start = this.startupRepository.findById(id).orElseThrow(InvalidStartupIdException::new);
        this.startupRepository.delete(start);
        return start;
    }

    @Override
    public Startup deactivate(Long id) {
        Startup startup = this.startupRepository.findById(id).orElseThrow(InvalidStartupIdException::new);
        startup.setActive(false);
        return this.startupRepository.save(startup);
    }

    @Override
    public Page<Startup> findPage(String name, Double valuation, Integer yearFounded, Industry industry, Long founderId, int pageNum, int pageSize) {
        Specification<Startup> specification = Specification.allOf(
                filterContainsText(Startup.class, "name", name),
                greaterThan(Startup.class, "valuation", valuation),
                greaterThan(Startup.class, "yearFounded", yearFounded),
                filterEqualsV(Startup.class, "industry", industry),
                filterEquals(Startup.class, "founder.id", founderId)
        );

        return this.startupRepository.findAll(
                specification,
                PageRequest.of(pageNum, pageSize));

    }
}
