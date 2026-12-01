const skills = [
 ['Java','Write console menus, validate input, and organize code into methods.'],
 ['C++','Use variables, loops, and conditions to solve small programming exercises.'],
 ['HTML','Structure a page with headings, links, images, and sections.'],
 ['SQL','Write basic queries to select and filter records in a table.'],
 ['CSS','Style text, colors, spacing, and layouts for web pages.']
];
document.querySelector('.skills').innerHTML = skills.map(([name,description]) => '<div><strong>'+name+'</strong><p>'+description+'</p><small>Beginner</small></div>').join('');
const links=[...document.querySelectorAll('.index a')];
function markSection(){
 let current=links[0];
 for(const link of links) if(document.querySelector(link.hash).getBoundingClientRect().top < innerHeight*.36) current=link;
 if(innerHeight+scrollY>=document.documentElement.scrollHeight-2) current=links.at(-1);
 links.forEach(link=>link===current?link.setAttribute('aria-current','location'):link.removeAttribute('aria-current'));
}
addEventListener('scroll',markSection,{passive:true});markSection();
