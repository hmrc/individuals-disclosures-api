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

import api.controllers.validators.Validator
import config.MockAppConfig
import support.UnitSpec
import v2.deleteDisclosures.model.request.DeleteDisclosuresRequestData

class DeleteDisclosuresValidatorFactorySpec extends UnitSpec with MockAppConfig {

  private val validNino      = "AA123456A"
  private val validTaxYear   = "2021-22"
  private val invalidNino    = "not-a-nino"
  private val invalidTaxYear = "not-a-tax-year"

  val validatorFactory = new DeleteDisclosuresValidatorFactory

  private trait Test {
    MockedAppConfig.minimumPermittedTaxYear.returns(2022).anyNumberOfTimes()
  }

  "DeleteDisclosuresValidatorFactory" should {
    "return the validator" when {
      "given any valid request" in new Test {
        val result: Validator[DeleteDisclosuresRequestData] = validatorFactory.validator(validNino, validTaxYear)

        result shouldBe a[DeleteDisclosuresValidator]
      }

      "given any invalid request" in new Test {
        val result: Validator[DeleteDisclosuresRequestData] = validatorFactory.validator(invalidNino, invalidTaxYear)

        result shouldBe a[DeleteDisclosuresValidator]
      }
    }
  }

}
