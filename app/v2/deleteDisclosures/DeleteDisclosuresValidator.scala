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
import api.controllers.validators.resolvers.{ResolveNino, ResolveTaxYear}
import api.models.errors.MtdError
import cats.data.Validated
import cats.implicits.catsSyntaxTuple2Semigroupal
import config.AppConfig
import v2.deleteDisclosures.model.request.DeleteDisclosuresRequestData

import javax.inject.{Inject, Singleton}

@Singleton
class DeleteDisclosuresValidator @Inject() (nino: String, taxYear: String)(implicit appConfig: AppConfig)
    extends Validator[DeleteDisclosuresRequestData] {

  def validate: Validated[Seq[MtdError], DeleteDisclosuresRequestData] =
    (
      ResolveNino(nino),
      ResolveTaxYear(minimumTaxYear = appConfig.minimumPermittedTaxYear, value = taxYear, error = None, path = None)
    ).mapN(DeleteDisclosuresRequestData.apply)

}
