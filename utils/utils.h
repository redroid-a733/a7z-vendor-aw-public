/*
 * Copyright 2023 Allwinnertech
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

/**
 * @brief Obtaining the Die ID of the Chip
 *
 * @return DieID in hex, eg. 0x18550004
 */
unsigned long long getSocDieID(void);

/**
 * @brief Obtaining the Mark ID of the Chip
 *
 * @return markid(16bit) in hex, eg. 0x7200
 */
unsigned long long getSocMarkID(void);



