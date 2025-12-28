<template>
  <i :class="['fas', iconClass]" :style="{ fontSize: size + 'px', color: color }"></i>
</template>

<script>
export default {
  name: 'UniIcons',
  props: {
    type: {
      type: String,
      default: ''
    },
    size: {
      type: [Number, String],
      default: 16
    },
    color: {
      type: String,
      default: '#333'
    }
  },
  computed: {
    iconClass() {
      const map = {
        'search': 'fa-magnifying-glass',
        'bell': 'fa-bell',
        'fire-filled': 'fa-fire',
        'compose': 'fa-pen-to-square',
        'trash': 'fa-trash-can',
        'back': 'fa-arrow-left',
        'more': 'fa-ellipsis',
        'checkbox-filled': 'fa-circle-check',
        'arrowright': 'fa-chevron-right'
      };
      return map[this.type] || 'fa-circle-question'; // default
    }
  }
}
</script>

<style scoped>
i {
  display: inline-block;
}
</style>

