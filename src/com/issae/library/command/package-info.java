/**
 * Command package implementing the Command pattern for UI action decoupling.
 * 
 * Design Pattern: Command
 * - Command: Interface for all executable actions
 * - Concrete commands: OpenMediaCommand, SearchCommand, AddMediaCommand, etc.
 * - Invoker: UI components (buttons, menu items)
 * - Receiver: Business logic components
 * 
 * This design decouples UI from business logic and enables undo/redo functionality.
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
package com.issae.library.command;
