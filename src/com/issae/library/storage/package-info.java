/**
 * Storage package handling data persistence using Adapter and Template Method patterns.
 * 
 * Design Patterns:
 * - Adapter: Converts different file formats (XML, CSV, Binary) to a unified interface
 * - Template Method: Standardizes the load/save workflow with customizable steps
 * 
 * Supported formats:
 * - XML: Manual parsing for student data (universite.xml)
 * - CSV: Manual parsing for bulk data import/export
 * - Binary: Java Serialization for full object persistence
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
package com.issae.library.storage;
