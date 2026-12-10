package io.github.gracegrc.adminconsoleservice.domain.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryAuthorityRequestDto;
import io.github.gracegrc.adminconsoleservice.domain.model.dto.RegulatoryAuthorityUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryApiAuthorityUpdateRequestDto;
import io.github.gracegrc.adminconsoleservice.service.model.dto.RegulatoryIngestionAuthorityRequestDto;
import org.junit.jupiter.api.Test;

class RegulatoryAuthorityMapperTest {

	@Test
	void toIngestionRequestCopiesTheFieldsAndAddsCreatedBy() {
		RegulatoryIngestionAuthorityRequestDto request = RegulatoryAuthorityMapper
			.toIngestionRequest(new RegulatoryAuthorityRequestDto("EBA", "EU"));

		assertThat(request).isEqualTo(new RegulatoryIngestionAuthorityRequestDto("EBA", "EU", "admin-console"));
	}

	@Test
	void toRegulatoryApiUpdateRequestCopiesEveryField() {
		RegulatoryApiAuthorityUpdateRequestDto request = RegulatoryAuthorityMapper
			.toRegulatoryApiUpdateRequest(new RegulatoryAuthorityUpdateRequestDto("EBA", "EU", false));

		assertThat(request).isEqualTo(new RegulatoryApiAuthorityUpdateRequestDto("EBA", "EU", false));
	}

}
