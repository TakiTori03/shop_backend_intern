package com.shop.apiservice.service.common;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shop.apiservice.mapper.GenericMapper;
import com.shop.shopcommon.constant.FieldName;
import com.shop.shopcommon.dto.ListResponse;
import com.shop.shopcommon.exception.payload.ResourceNotFoundException;
import com.shop.shopcommon.util.SearchUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface CrudService<ID, I, O> {
    ListResponse<O> findAll(int page, int size, String sort, String filter, String search, boolean all);

    O findById(ID id);

    O save(I request);

    O save(ID id, I request);

    void delete(ID id);

    void delete(List<ID> ids);

    default O save(JsonNode request, Class<I> requestType) {
        ObjectMapper mapper = new ObjectMapper();
        I typedRequest = mapper.convertValue(request, requestType);
        return save(typedRequest);
    }

    default O save(ID id, JsonNode request, Class<I> requestType) {
        ObjectMapper mapper = new ObjectMapper();
        I typedRequest = mapper.convertValue(request, requestType);
        return save(id, typedRequest);
    }

    default <E> ListResponse<O> defaultFindAll(
            int page, int size,
            String sort, String filter,
            String search, boolean all,
            List<String> searchFields,
            JpaSpecificationExecutor<E> repository,
            GenericMapper<E, I, O> mapper) {

        //  Xử lý Sort
        Sort sortOrder = Sort.unsorted();
        if (sort != null && sort.contains(",")) {
            String[] parts = sort.split(",");
            sortOrder = Sort.by(Sort.Direction.fromString(parts[1]), parts[0]);
        }

        // 2. Tạo Pageable
        Pageable pageable = all ? Pageable.unpaged() : PageRequest.of(page - 1, size, sortOrder);

        // Xử lý filter & search = specification thuan
        Specification<E> spec = Specification.where(null);

        // Thêm logic Search
        if (search != null && !search.isEmpty()) {
            spec = spec.and(SearchUtil.parse(search, searchFields));
        }

        // Thêm filter thuan
        if (filter != null && filter.contains(":")) {
            String[] parts = filter.split(":");
            spec = spec.and((root, query, cb) -> cb.equal(root.get(parts[0]), parts[1]));
        }

        Page<E> entities = repository.findAll(spec, pageable);

        return new ListResponse<>(
                mapper.entityToResponse(entities.getContent()),
                entities
        );
    }

    default <E> O defaultFindById(ID id, JpaRepository<E, ID> repository, GenericMapper<E, I, O> mapper, String resourceName) {
        return repository.findById(id)
                .map(mapper::entityToResponse)
                .orElseThrow(() -> new ResourceNotFoundException(resourceName, "id", id));
    }

    default <E> O defaultSave(I request, JpaRepository<E, ID> repository, GenericMapper<E, I, O> mapper) {
        E entity = mapper.requestToEntity(request);
        return mapper.entityToResponse(repository.save(entity));
    }

    default <E> O defaultSave(ID id, I request,
                              JpaRepository<E, ID> repository,
                              GenericMapper<E, I, O> mapper,
                              String resourceName) {
        return repository.findById(id)
                .map(existingEntity -> mapper.partialUpdate(existingEntity, request))
                .map(repository::save)
                .map(mapper::entityToResponse)
                .orElseThrow(() -> new ResourceNotFoundException(resourceName, FieldName.ID, id));
    }

}
