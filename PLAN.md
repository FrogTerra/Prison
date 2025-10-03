# Custom Item Plugin - Development Plan

## Project Overview
A Paper API plugin that allows operators to create custom items with special attributes through a GUI interface. Items can be stored, retrieved, and distributed to players.

## Core Features
1. **Custom Item Creation GUI** - Interactive interface for creating items
2. **Item Attribute System** - Health, damage, and material gathering bonuse

## Development Phases

### Phase 1: Core Infrastructure
- Set up Maven project with dependencies
- Create main plugin class with static instance
- Implement basic command structure
- Set up MiniMessage utilities

## Technical Specifications

### Dependencies
- Paper API 1.21.8
- Lombok
- Gson for JSON storage

### Data Storage Format
Items stored as JSON files with structure:
```json
{
  "id": "uuid",
  "name": "Item Name",
  "material": "DIAMOND_SWORD",
  "lore": ["Line 1", "Line 2"],
  "attributes": {
    "health": 10,
    "damage": 5,
    "gatheringBonuses": {
      "COAL_ORE": 5,
      "STONE": 10
    }
  }
}
```

### Permissions
- `customitems.admin` - Access to /item command and creation GUI
- `customitems.use` - Use custom items
- `customitems.shop` - Access shop GUI

### Commands
- `/item` - Open main item management GUI
- `/item give <player> <itemId>` - Give custom item to player
- `/item create` - Open item creation GUI
- `/item list` - List all custom items