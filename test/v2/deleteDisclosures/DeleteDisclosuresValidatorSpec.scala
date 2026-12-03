/*
 * Copyright 2026 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package v2.deleteDisclosures

import api.models.domain.{Nino, TaxYear}
import api.models.errors.*
import config.MockAppConfig
import support.UnitSpec
import v2.deleteDisclosures.model.request.DeleteDisclosuresRequestData

class DeleteDisclosuresValidatorSpec extends UnitSpec with MockAppConfig {

  private implicit val correlationId: String = "1234"

  private val validNino: String    = "AA123456A"
  private val validTaxYear: String = "2026-27"

  private val validatorFactory = new DeleteDisclosuresValidatorFactory

  private def validator(nino: String, taxYear: String) = validatorFactory.validator(nino, taxYear)

  trait Test {
    MockedAppConfig.minimumPermittedTaxYear.returns(2022).anyNumberOfTimes()
  }

  "DeleteDisclosuresValidator" should {
    "return the parsed domain object" when {
      "a valid request is supplied" in new Test {
        val result: Either[ErrorWrapper, DeleteDisclosuresRequestData] =
          validator(validNino, validTaxYear).validateAndWrapResult()

        result shouldBe Right(DeleteDisclosuresRequestData(Nino(validNino), TaxYear.fromMtd(validTaxYear)))
      }
    }

    "return NinoFormatError error" when {
      "an invalid nino is supplied" in new Test {
        val result: Either[ErrorWrapper, DeleteDisclosuresRequestData] =
          validator("A12344A", validTaxYear).validateAndWrapResult()

        result shouldBe Left(ErrorWrapper(correlationId, NinoFormatError))
      }
    }

    "return TaxYearFormatError" when {
      "given an invalid tax year" in new Test {
        val result: Either[ErrorWrapper, DeleteDisclosuresRequestData] =
          validator(validNino, "2026").validateAndWrapResult()

        result shouldBe Left(ErrorWrapper(correlationId, TaxYearFormatError))
      }
    }

    "return RuleTaxYearRangeInvalidError" when {
      "given a tax year range of more than one year" in new Test {
        val result: Either[ErrorWrapper, DeleteDisclosuresRequestData] =
          validator(validNino, "2026-28").validateAndWrapResult()

        result shouldBe Left(ErrorWrapper(correlationId, RuleTaxYearRangeInvalidError))
      }
    }

    "return RuleTaxYearNotSupportedError" when {
      "given a tax year before the minimum" in new Test {
        val result: Either[ErrorWrapper, DeleteDisclosuresRequestData] =
          validator(validNino, "2016-17").validateAndWrapResult()

        result shouldBe Left(ErrorWrapper(correlationId, RuleTaxYearNotSupportedError))
      }
    }
  }

}
