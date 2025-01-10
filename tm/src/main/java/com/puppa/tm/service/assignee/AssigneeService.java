package com.puppa.tm.service.assignee;

import com.puppa.tm.dto.assignee.AssigneeRequest;
import com.puppa.tm.entity.area.Area;
import com.puppa.tm.entity.assignee.Assignee;
import com.puppa.tm.repository.assignee.AssigneeRepository;
import com.puppa.tm.repository.area.AreaRepository; // Import AreaRepository
import com.puppa.tm.utility.constants.MessageConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AssigneeService {

    private final AssigneeRepository assigneeRepository;
    private final AreaRepository areaRepository;

    @Autowired
    public AssigneeService(final AssigneeRepository assigneeRepository, final AreaRepository areaRepository) {
        this.assigneeRepository = assigneeRepository;
        this.areaRepository = areaRepository;
    }

    public List<Assignee> getAllAssignees() {
        return assigneeRepository.findByIsDeletedFalse();
    }

    public Optional<Assignee> getAssigneeById(final Long id) {
        return assigneeRepository.findByIdAndIsDeletedFalse(id);
    }

    public Assignee createAssignee(final AssigneeRequest assigneeRequest) {
        Area homeLocation = areaRepository.findById(assigneeRequest.getHomeLocation())
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.AREA_NOT_FOUND));

        Assignee assignee = new Assignee();
        assignee.setName(assigneeRequest.getName());
        assignee.setPhone(assigneeRequest.getPhone());
        assignee.setGender(assigneeRequest.getGender());
        assignee.setHomeLocation(homeLocation);
        return assigneeRepository.save(assignee);
    }

    public Assignee updateAssignee(final Long id, final AssigneeRequest assigneeRequest) {
        Area homeLocation = areaRepository.findById(assigneeRequest.getHomeLocation())
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.AREA_NOT_FOUND));

        Assignee assignee = assigneeRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.ASSIGNEE_NOT_FOUND));
        assignee.setName(assigneeRequest.getName());
        assignee.setPhone(assigneeRequest.getPhone());
        assignee.setGender(assigneeRequest.getGender());
        assignee.setHomeLocation(homeLocation);
        return assigneeRepository.save(assignee);
    }

    public Assignee deleteAssignee(final Long id) {
        Assignee assignee = assigneeRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new IllegalArgumentException(MessageConstants.ASSIGNEE_NOT_FOUND));
        assignee.setIsDeleted(true);
        return assigneeRepository.save(assignee);
    }
}
