package com.shop.apiservice.service.common;

import com.shop.apiservice.dto.ListResponse;
import com.shop.apiservice.mapper.GenericMapper;
import com.shop.shopcommon.constant.ActionType;
import com.shop.shopcommon.constant.FieldName;
import com.shop.shopcommon.dto.event.NotificationEvent;
import com.shop.shopcommon.entity.BaseEntity;
import com.shop.shopcommon.entity.User;
import com.shop.shopcommon.entity.behavior.SoftDeletable;
import com.shop.shopcommon.exception.payload.ResourceNotFoundException;
import jakarta.transaction.Transactional;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Scope;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
@Setter
@Scope("prototype")
public class GenericService<E extends BaseEntity, I, O> implements CrudService<Long, I, O> {

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    private JpaRepository<E, Long> repository;
    private JpaSpecificationExecutor<E> specificationExecutor;
    private GenericMapper<E, I, O> mapper;
    private List<String> searchFields;
    private String resourceName;

    public <R extends JpaRepository<E, Long> & JpaSpecificationExecutor<E>> GenericService<E, I, O> init(
            R repository,
            GenericMapper<E, I, O> mapper,
            List<String> searchFields,
            String resourceName) {
        this.setRepository(repository);
        this.setSpecificationExecutor(repository);
        this.setMapper(mapper);
        this.setSearchFields(searchFields);
        this.setResourceName(resourceName);
        return this;
    }

    @Override
    public ListResponse<O> findAll(int page, int size, String sort, String filter, String search, boolean all) {
        return defaultFindAll(page, size, sort, filter, search, all, searchFields, specificationExecutor, mapper);
    }

    @Override
    public O findById(Long id) {
        return defaultFindById(id, repository, mapper, resourceName);
    }

    @Override
    public O save(I request) {
        return defaultSave(request, repository, mapper);
    }

    @Override
    public O save(Long id, I request) {
        return defaultSave(id, request, repository, mapper, resourceName);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        E entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(resourceName, FieldName.ID, id));
        if (entity instanceof SoftDeletable deletableEntity) {
            if (entity instanceof User user) {
                eventPublisher.publishEvent(new NotificationEvent(user.getEmail(),
                        "Delete Account!",
                        ActionType.DELETED_ACCOUNT,
                        Map.of("id", user.getId())));
            }
            deletableEntity.maskUniqueFields();
            repository.saveAndFlush(entity);

        }
        repository.delete(entity);
    }

    @Override
    @Transactional
    public void delete(List<Long> ids) {
        ids.forEach(this::delete);
    }
}
