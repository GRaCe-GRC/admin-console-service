package io.github.gracegrc.adminconsoleservice.domain.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.gracegrc.adminconsoleservice.domain.model.dto.ReviewStatus;
import io.github.gracegrc.adminconsoleservice.service.model.dto.UpstreamReviewStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class ReviewMapperTest {

	@ParameterizedTest
	@EnumSource(UpstreamReviewStatus.class)
	void toReviewStatusKeepsTheName(UpstreamReviewStatus status) {
		assertThat(ReviewMapper.toReviewStatus(status)).isEqualTo(ReviewStatus.valueOf(status.name()));
	}

	@Test
	void toReviewStatusOfNullIsNull() {
		assertThat(ReviewMapper.toReviewStatus(null)).isNull();
	}

	@ParameterizedTest
	@EnumSource(ReviewStatus.class)
	void toUpstreamReviewStatusKeepsTheName(ReviewStatus status) {
		assertThat(ReviewMapper.toUpstreamReviewStatus(status)).isEqualTo(UpstreamReviewStatus.valueOf(status.name()));
	}

	@Test
	void toUpstreamReviewStatusOfNullIsNull() {
		assertThat(ReviewMapper.toUpstreamReviewStatus(null)).isNull();
	}

}
