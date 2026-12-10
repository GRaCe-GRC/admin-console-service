package io.github.gracegrc.adminconsoleservice.domain.service;

import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryAuthorityRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryAuthorityUpdateRequestDto;
import java.util.UUID;

public interface RegulatoryAuthorityService {

	UUID createAuthority(RegulatoryAuthorityRequestDto request);

	void updateAuthority(UUID id, RegulatoryAuthorityUpdateRequestDto request);

	void deleteAuthority(UUID id);

}
